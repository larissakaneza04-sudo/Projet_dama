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

public class ProductActivity extends AppCompatActivity {

    private RecyclerView recyclerViewProducts;
    private ProgressBar progressBar;
    private TextView tvErrorMessage;
    private Button btnLogout;
    private ProductAdapter productAdapter;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product);

        recyclerViewProducts = findViewById(R.id.recyclerViewProducts);
        progressBar = findViewById(R.id.progressBar);
        tvErrorMessage = findViewById(R.id.tvErrorMessage);
        btnLogout = findViewById(R.id.btnLogout);

        // Configuration du RecyclerView
        productList = new ArrayList<>();
        productAdapter = new ProductAdapter(productList, this);
        recyclerViewProducts.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewProducts.setAdapter(productAdapter);

        // Charger les produits depuis l'API
        loadProducts();

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Retour à la page de connexion
                Toast.makeText(ProductActivity.this, "Déconnexion", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ProductActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);
        tvErrorMessage.setVisibility(View.GONE);
        new FetchProductsTask().execute("https://fakestoreapi.com/products");
    }

    private class FetchProductsTask extends AsyncTask<String, Void, String> {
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
                    List<Product> products = new ArrayList<>();
                    
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Product product = new Product();
                        product.setId(jsonObject.getInt("id"));
                        product.setTitle(jsonObject.getString("title"));
                        product.setPrice(jsonObject.getDouble("price"));
                        product.setDescription(jsonObject.getString("description"));
                        product.setImage(jsonObject.getString("image"));
                        product.setCategory(jsonObject.getString("category"));
                        products.add(product);
                    }
                    
                    productList.clear();
                    productList.addAll(products);
                    productAdapter.notifyDataSetChanged();
                    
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
        Toast.makeText(ProductActivity.this, message, Toast.LENGTH_LONG).show();
    }

    public void showProductDetailsDialog(Product product) {
        // Créer un dialogue personnalisé
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        
        // Inflater le layout du dialogue
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_item_details, null);
        
        // Références aux vues du dialogue
        TextView tvItemName = dialogView.findViewById(R.id.tvItemName);
        TextView tvItemPrice = dialogView.findViewById(R.id.tvItemPrice);
        TextView tvItemQuantite = dialogView.findViewById(R.id.tvItemQuantite);
        TextView tvItemId = dialogView.findViewById(R.id.tvItemId);
        Button btnClose = dialogView.findViewById(R.id.btnClose);
        
        // Remplir les vues avec les données du produit
        tvItemName.setText(product.getTitle());
        tvItemPrice.setText("$" + String.format("%.2f", product.getPrice()));
        tvItemQuantite.setText("1"); // Valeur par défaut car Product n'a pas de quantité
        tvItemId.setText(String.valueOf(product.getId()));
        
        // Créer le dialogue
        android.app.AlertDialog dialog = builder.setView(dialogView).create();
        
        // Gérer le clic sur le bouton fermer
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        
        dialog.show();
    }

    private void deleteProduct(int productId) {
        new DeleteProductTask().execute("https://fakestoreapi.com/products/" + productId);
    }

    private void showEditProductDialog(Product product) {
        // Créer un dialogue personnalisé pour la modification
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        
        // Inflater le layout du dialogue
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_post, null);
        
        // Références aux vues du dialogue
        EditText etEditTitle = dialogView.findViewById(R.id.etEditTitle);
        EditText etEditBody = dialogView.findViewById(R.id.etEditBody);
        
        // Pré-remplir les champs avec les données actuelles
        etEditTitle.setText(product.getTitle());
        etEditBody.setText(product.getDescription());
        
        builder.setView(dialogView)
                .setTitle("Modifier le Produit")
                .setPositiveButton("Sauvegarder", (dialog, which) -> {
                    String newTitle = etEditTitle.getText().toString().trim();
                    String newDescription = etEditBody.getText().toString().trim();
                    
                    if (newTitle.isEmpty()) {
                        Toast.makeText(this, "Le titre ne peut pas être vide", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (newDescription.isEmpty()) {
                        Toast.makeText(this, "La description ne peut pas être vide", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    // Mettre à jour l'objet Product
                    product.setTitle(newTitle);
                    product.setDescription(newDescription);
                    
                    // Appeler l'API pour sauvegarder
                    new UpdateProductTask().execute(product);
                })
                .setNegativeButton("Annuler", (dialog, which) -> {
                    // Ne rien faire, fermer simplement le dialogue
                })
                .show();
    }

    private class DeleteProductTask extends AsyncTask<String, Void, Boolean> {
        private String errorMessage = "";

        @Override
        protected Boolean doInBackground(String... urls) {
            try {
                String urlString = urls[0];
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
                
                return responseCode == HttpURLConnection.HTTP_OK || responseCode == 204;
                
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
                Toast.makeText(ProductActivity.this, "Produit supprimé avec succès", Toast.LENGTH_SHORT).show();
                // Rafraîchir la liste des produits
                loadProducts();
            } else {
                Toast.makeText(ProductActivity.this, 
                    "Échec de la suppression: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        }
    }

    private class UpdateProductTask extends AsyncTask<Product, Void, Boolean> {
        private String errorMessage = "";

        @Override
        protected Boolean doInBackground(Product... products) {
            try {
                Product product = products[0];
                String urlString = "https://fakestoreapi.com/products/" + product.getId();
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
                JSONObject jsonProduct = new JSONObject();
                jsonProduct.put("title", product.getTitle());
                jsonProduct.put("price", product.getPrice());
                jsonProduct.put("description", product.getDescription());
                jsonProduct.put("image", product.getImage());
                jsonProduct.put("category", product.getCategory());
                
                // Envoyer les données
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = jsonProduct.toString().getBytes(StandardCharsets.UTF_8);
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
                Toast.makeText(ProductActivity.this, "Produit modifié avec succès", Toast.LENGTH_SHORT).show();
                // Rafraîchir la liste des produits
                loadProducts();
            } else {
                Toast.makeText(ProductActivity.this, 
                    "Échec de la mise à jour: " + errorMessage, Toast.LENGTH_LONG).show();
            }
        }
    }
}
