package com.example.mydama;

import android.content.Intent;
import android.os.Bundle;
import android.os.AsyncTask;
import android.view.View;
import android.widget.Button;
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
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private Button btnLogout;
    private RecyclerView recyclerViewPosts;
    private ProgressBar progressBar;
    private TextView tvErrorMessage;
    private List<Device> deviceList;
    private DeviceAdapter deviceAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        btnLogout = findViewById(R.id.btnLogout);
        recyclerViewPosts = findViewById(R.id.recyclerViewPosts);
        progressBar = findViewById(R.id.progressBar);
        tvErrorMessage = findViewById(R.id.tvErrorMessage);

        // Configuration du RecyclerView
        deviceList = new ArrayList<>();
        deviceAdapter = new DeviceAdapter(deviceList, this);
        recyclerViewPosts.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewPosts.setAdapter(deviceAdapter);

        // Charger les posts depuis l'API
        loadPosts();

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Retour à la page de connexion
                Toast.makeText(DashboardActivity.this, "Déconnexion", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(DashboardActivity.this, MainActivity.class);
                startActivity(intent);
                finish(); // Fermer l'activité actuelle
            }
        });
    }

    private void loadPosts() {
        progressBar.setVisibility(View.VISIBLE);
        tvErrorMessage.setVisibility(View.GONE);
        new FetchDevicesTask().execute("https://api.restful-api.dev/objects");
    }

    private class FetchDevicesTask extends AsyncTask<String, Void, String> {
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
                    List<Device> devices = new ArrayList<>();
                    
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Device device = new Device();
                        device.setId(jsonObject.getString("id"));
                        device.setName(jsonObject.getString("name"));
                        
                        // Parser les données imbriquées
                        if (jsonObject.has("data")) {
                            JSONObject dataObject = jsonObject.getJSONObject("data");
                            Device.DeviceData deviceData = new Device.DeviceData();
                            deviceData.setColor(dataObject.optString("color", ""));
                            deviceData.setCapacity(dataObject.optString("capacity", ""));
                            device.setData(deviceData);
                        }
                        
                        devices.add(device);
                    }
                    
                    deviceList.clear();
                    deviceList.addAll(devices);
                    deviceAdapter.notifyDataSetChanged();
                    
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
        Toast.makeText(DashboardActivity.this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == 1 && resultCode == RESULT_OK) {
            // Un device a été supprimé, rafraîchir la liste
            if (data != null && data.hasExtra("deleted_post_id")) {
                int deletedDeviceId = Integer.parseInt(data.getStringExtra("deleted_post_id"));
                
                // Supprimer le device de la liste locale
                for (int i = 0; i < deviceList.size(); i++) {
                    if (Integer.parseInt(deviceList.get(i).getId()) == deletedDeviceId) {
                        deviceList.remove(i);
                        deviceAdapter.notifyItemRemoved(i);
                        deviceAdapter.notifyItemRangeChanged(i, deviceList.size());
                        Toast.makeText(this, "Device supprimé de la liste", Toast.LENGTH_SHORT).show();
                        break;
                    }
                }
            }
        }
    }
}
