package com.example.mydama;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class UserActivity extends AppCompatActivity {

    private RecyclerView recyclerViewUsers;
    private ProgressBar progressBar;
    private TextView tvErrorMessage;
    private Button btnAdd;
    private UserAdapter userAdapter;
    private List<User> userList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user);

        recyclerViewUsers = findViewById(R.id.recyclerViewUsers);
        progressBar = findViewById(R.id.progressBar);
        tvErrorMessage = findViewById(R.id.tvErrorMessage);
        btnAdd = findViewById(R.id.btnAdd);

        // Configuration du RecyclerView
        userList = new ArrayList<>();
        userAdapter = new UserAdapter(userList, this);
        recyclerViewUsers.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewUsers.setAdapter(userAdapter);

        // Charger les utilisateurs depuis l'API
        loadUsers();

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddUserDialog();
            }
        });
    }

    private void loadUsers() {
        progressBar.setVisibility(View.VISIBLE);
        tvErrorMessage.setVisibility(View.GONE);
        new FetchUsersTask().execute("https://crudcrud.com/api/aae27958ed5e4360873ae172266a3fb6/users");
    }

    private class FetchUsersTask extends AsyncTask<String, Void, String> {
        private String errorMessage = "";

        @Override
        protected String doInBackground(String... urls) {
            try {
                String urlString = urls[0];
                System.out.println("Tentative de connexion à: " + urlString);
                
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("User-Agent", "MyDama-App");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                int responseCode = connection.getResponseCode();
                System.out.println("Code de réponse: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    connection.disconnect();
                    return response.toString();
                } else {
                    errorMessage = "Code de réponse: " + responseCode;
                    connection.disconnect();
                    return null;
                }
            } catch (IOException e) {
                errorMessage = "Erreur de connexion: " + e.getMessage();
                System.out.println("Exception: " + errorMessage);
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(String response) {
            progressBar.setVisibility(View.GONE);
            
            if (response != null) {
                try {
                    JSONArray jsonArray = new JSONArray(response);
                    List<User> users = new ArrayList<>();
                    
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        User user = new User();
                        user.set_id(jsonObject.getString("_id"));
                        user.setName(jsonObject.getString("name"));
                        user.setPrice(jsonObject.getInt("price"));
                        user.setQuantite(jsonObject.getInt("quantite"));
                        users.add(user);
                    }
                    
                    userList.clear();
                    userList.addAll(users);
                    userAdapter.notifyDataSetChanged();
                    
                } catch (JSONException e) {
                    errorMessage = "Erreur de parsing JSON: " + e.getMessage();
                    showError(errorMessage);
                }
            } else {
                showError(errorMessage);
            }
        }
    }

    private void showError(String message) {
        tvErrorMessage.setText(message);
        tvErrorMessage.setVisibility(View.VISIBLE);
        Toast.makeText(UserActivity.this, message, Toast.LENGTH_LONG).show();
    }

    public void showItemDetails(User user) {
        // Créer un dialogue personnalisé
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        
        // Inflater le layout du dialogue
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_item_details, null);
        
        // Références aux vues du dialogue
        TextView tvItemName = dialogView.findViewById(R.id.tvItemName);
        TextView tvItemPrice = dialogView.findViewById(R.id.tvItemPrice);
        TextView tvItemQuantite = dialogView.findViewById(R.id.tvItemQuantite);
        TextView tvItemId = dialogView.findViewById(R.id.tvItemId);
        Button btnClose = dialogView.findViewById(R.id.btnClose);
        
        // Remplir les vues avec les données de l'utilisateur
        tvItemName.setText(user.getName());
        tvItemPrice.setText("$" + String.format("%d", user.getPrice()));
        tvItemQuantite.setText(String.valueOf(user.getQuantite()));
        tvItemId.setText(user.get_id());
        
        // Créer le dialogue
        androidx.appcompat.app.AlertDialog dialog = builder.setView(dialogView).create();
        
        // Gérer le clic sur le bouton fermer
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        
        dialog.show();
    }

    public void showEditDialog(User user, int position) {
        // Créer un dialogue personnalisé
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        
        // Inflater le layout du dialogue
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_user, null);
        
        // Références aux vues du dialogue
        EditText etEditName = dialogView.findViewById(R.id.etEditName);
        EditText etEditPrice = dialogView.findViewById(R.id.etEditPrice);
        EditText etEditQuantite = dialogView.findViewById(R.id.etEditQuantite);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        
        // Pré-remplir les champs avec les données actuelles
        etEditName.setText(user.getName());
        etEditPrice.setText(String.valueOf(user.getPrice()));
        etEditQuantite.setText(String.valueOf(user.getQuantite()));
        
        // Créer le dialogue
        androidx.appcompat.app.AlertDialog dialog = builder.setView(dialogView).create();
        
        // Gérer le clic sur le bouton annuler
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        
        // Gérer le clic sur le bouton sauvegarder
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etEditName.getText().toString().trim();
                String priceStr = etEditPrice.getText().toString().trim();
                String quantiteStr = etEditQuantite.getText().toString().trim();
                
                if (name.isEmpty()) {
                    Toast.makeText(UserActivity.this, "Le nom ne peut pas être vide", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                if (priceStr.isEmpty()) {
                    Toast.makeText(UserActivity.this, "Le prix ne peut pas être vide", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                if (quantiteStr.isEmpty()) {
                    Toast.makeText(UserActivity.this, "La quantité ne peut pas être vide", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                try {
                    int price = Integer.parseInt(priceStr);
                    int quantite = Integer.parseInt(quantiteStr);
                    
                    // Mettre à jour l'objet User
                    user.setName(name);
                    user.setPrice(price);
                    user.setQuantite(quantite);
                    
                    // Appeler l'API pour sauvegarder
                    new UpdateUserTask().execute(user, position);
                    dialog.dismiss();
                    
                } catch (NumberFormatException e) {
                    Toast.makeText(UserActivity.this, "Le prix et la quantité doivent être des nombres", Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        dialog.show();
    }

    private class UpdateUserTask extends AsyncTask<Object, Void, Boolean> {
        private String errorMessage = "";
        private int position;

        @Override
        protected Boolean doInBackground(Object... params) {
            try {
                User user = (User) params[0];
                position = (int) params[1];
                String urlString = "https://crudcrud.com/api/aae27958ed5e4360873ae172266a3fb6/users/" + user.get_id();
                System.out.println("Tentative de mise à jour: " + urlString);
                
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("PUT");
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                connection.setRequestProperty("User-Agent", "MyDama-App");
                connection.setDoOutput(true);
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                // Créer le corps JSON
                JSONObject jsonUser = new JSONObject();
                jsonUser.put("name", user.getName());
                jsonUser.put("price", user.getPrice());
                jsonUser.put("quantite", user.getQuantite());
                
                // Envoyer les données
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = jsonUser.toString().getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                int responseCode = connection.getResponseCode();
                System.out.println("Code de réponse PUT: " + responseCode);
                
                connection.disconnect();
                
                return responseCode == HttpURLConnection.HTTP_OK || responseCode == 200;
                
            } catch (Exception e) {
                errorMessage = "Erreur réseau: " + e.getMessage();
                System.out.println("Exception réseau: " + errorMessage);
                e.printStackTrace();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Toast.makeText(UserActivity.this, "Produit modifié avec succès", Toast.LENGTH_SHORT).show();
                
                // Mettre à jour l'item dans la liste
                if (position >= 0 && position < userList.size()) {
                    userAdapter.notifyItemChanged(position);
                }
            } else {
                Toast.makeText(UserActivity.this, 
                    "Échec de la modification: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        }
    }

    private void showAddUserDialog() {
        // Créer un dialogue personnalisé
        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(this);
        
        // Inflater le layout du dialogue
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_user, null);
        
        // Références aux vues du dialogue
        EditText etUserName = dialogView.findViewById(R.id.etUserName);
        EditText etUserPrice = dialogView.findViewById(R.id.etUserPrice);
        EditText etUserQuantite = dialogView.findViewById(R.id.etUserQuantite);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        
        // Créer le dialogue
        androidx.appcompat.app.AlertDialog dialog = builder.setView(dialogView).create();
        
        // Gérer le clic sur le bouton annuler
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        
        // Gérer le clic sur le bouton enregistrer
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etUserName.getText().toString().trim();
                String priceStr = etUserPrice.getText().toString().trim();
                String quantiteStr = etUserQuantite.getText().toString().trim();
                
                if (name.isEmpty()) {
                    Toast.makeText(UserActivity.this, "Le nom ne peut pas être vide", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                if (priceStr.isEmpty()) {
                    Toast.makeText(UserActivity.this, "Le prix ne peut pas être vide", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                if (quantiteStr.isEmpty()) {
                    Toast.makeText(UserActivity.this, "La quantité ne peut pas être vide", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                try {
                    int price = Integer.parseInt(priceStr);
                    int quantite = Integer.parseInt(quantiteStr);
                    
                    // Créer le nouvel utilisateur
                    User newUser = new User();
                    newUser.setName(name);
                    newUser.setPrice(price);
                    newUser.setQuantite(quantite);
                    
                    // Appeler l'API pour sauvegarder
                    new AddUserTask().execute(newUser);
                    dialog.dismiss();
                    
                } catch (NumberFormatException e) {
                    Toast.makeText(UserActivity.this, "Le prix et la quantité doivent être des nombres", Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        dialog.show();
    }

    private class AddUserTask extends AsyncTask<User, Void, User> {
        private String errorMessage = "";

        @Override
        protected User doInBackground(User... users) {
            try {
                User user = users[0];
                String urlString = "https://crudcrud.com/api/aae27958ed5e4360873ae172266a3fb6/users";
                System.out.println("Tentative d'ajout: " + urlString);
                
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                connection.setRequestProperty("User-Agent", "MyDama-App");
                connection.setDoOutput(true);
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                // Créer le corps JSON
                JSONObject jsonUser = new JSONObject();
                jsonUser.put("name", user.getName());
                jsonUser.put("price", user.getPrice());
                jsonUser.put("quantite", user.getQuantite());
                
                // Envoyer les données
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = jsonUser.toString().getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                int responseCode = connection.getResponseCode();
                System.out.println("Code de réponse POST: " + responseCode);
                
                if (responseCode == HttpURLConnection.HTTP_CREATED || responseCode == 200) {
                    // Lire la réponse pour obtenir l'ID généré
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();
                    
                    // Parser la réponse pour obtenir l'ID
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    user.set_id(jsonResponse.getString("_id"));
                    
                    connection.disconnect();
                    return user;
                } else {
                    errorMessage = "Code de réponse: " + responseCode;
                    connection.disconnect();
                    return null;
                }
                
            } catch (Exception e) {
                errorMessage = "Erreur réseau: " + e.getMessage();
                System.out.println("Exception réseau: " + errorMessage);
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(User user) {
            if (user != null) {
                // Ajouter le nouvel utilisateur à la liste
                userList.add(0, user); // Ajouter au début de la liste
                userAdapter.notifyItemInserted(0);
                userAdapter.notifyItemRangeChanged(0, userList.size());
                
                Toast.makeText(UserActivity.this, "Utilisateur ajouté avec succès", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(UserActivity.this, 
                    "Échec de l'ajout: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        }
    }

    public void deleteUser(String userId, int position) {
        // Récupérer le nom de l'utilisateur pour la confirmation
        User user = userList.get(position);
        String userName = user.getName();
        
        // Créer une boîte de dialogue de confirmation
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Confirmation de suppression")
                .setMessage("Êtes-vous sûr de vouloir supprimer l'utilisateur \"" + userName + "\" ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    // L'utilisateur a confirmé, procéder à la suppression
                    new DeleteUserTask().execute("https://crudcrud.com/api/aae27958ed5e4360873ae172266a3fb6/users/" + userId, position);
                })
                .setNegativeButton("Annuler", (dialog, which) -> {
                    // L'utilisateur a annulé, ne rien faire
                    dialog.dismiss();
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private class DeleteUserTask extends AsyncTask<Object, Void, Boolean> {
        private String errorMessage = "";
        private int position;

        @Override
        protected Boolean doInBackground(Object... params) {
            try {
                String urlString = (String) params[0];
                position = (int) params[1];
                System.out.println("Tentative de suppression: " + urlString);
                
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("DELETE");
                connection.setRequestProperty("User-Agent", "MyDama-App");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);

                int responseCode = connection.getResponseCode();
                System.out.println("Code de réponse DELETE: " + responseCode);
                
                connection.disconnect();
                
                return responseCode == HttpURLConnection.HTTP_OK || responseCode == 200 || responseCode == 204;
                
            } catch (IOException e) {
                errorMessage = "Erreur réseau: " + e.getMessage();
                System.out.println("Exception réseau: " + errorMessage);
                e.printStackTrace();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Toast.makeText(UserActivity.this, "Utilisateur supprimé avec succès", Toast.LENGTH_SHORT).show();
                
                // Supprimer l'item de la liste
                if (position >= 0 && position < userList.size()) {
                    userList.remove(position);
                    userAdapter.notifyItemRemoved(position);
                    userAdapter.notifyItemRangeChanged(position, userList.size());
                }
            } else {
                Toast.makeText(UserActivity.this, 
                    "Échec de la suppression: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        }
    }
}
