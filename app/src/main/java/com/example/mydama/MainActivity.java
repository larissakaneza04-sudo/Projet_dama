package com.example.mydama;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button btnLogin;
    private TextView tvError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Nettoyer le cache de l'application
        clearApplicationCache();

        // Initialisation des vues
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvError = findViewById(R.id.tvError);
        
        // Charger l'image de bouteilles de boissons depuis une URL
        ImageView imageView = (ImageView) findViewById(R.id.imageView);
        loadImageFromUrl(imageView, "https://picsum.photos/seed/bouteilles-boissons/200/200.jpg");

        
        // Gestion du clic sur le bouton de connexion
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String username = etUsername.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                // Si connexion réussie, naviguer vers UserActivity
                if (username.equals("Admin") && password.equals("1234")) {
                    Toast.makeText(MainActivity.this, "Connexion réussie !", Toast.LENGTH_SHORT).show();
                    
                    // Démarrer UserActivity
                    Intent intent = new Intent(MainActivity.this, UserActivity.class);
                    startActivity(intent);
                    finish(); // Fermer l'activité de connexion
                    
                } else {
                    // Afficher un message d'erreur
                    tvError.setText("Identifiant ou mot de passe incorrect");
                    tvError.setVisibility(View.VISIBLE);
                    Toast.makeText(MainActivity.this, "Échec de la connexion", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void clearApplicationCache() {
        try {
            // Nettoyer le cache de l'application
            File cacheDir = getCacheDir();
            if (cacheDir != null && cacheDir.exists()) {
                deleteDir(cacheDir);
            }
            
            // Nettoyer le cache externe si disponible
            File externalCacheDir = getExternalCacheDir();
            if (externalCacheDir != null && externalCacheDir.exists()) {
                deleteDir(externalCacheDir);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            if (children != null) {
                for (String child : children) {
                    File temp = new File(dir, child);
                    if (temp.isDirectory()) {
                        deleteDir(temp);
                    } else {
                        temp.delete();
                    }
                }
            }
            dir.delete();
        }
    }

    private void loadImageFromUrl(ImageView imageView, String url) {
        new AsyncTask<String, Void, Bitmap>() {
            @Override
            protected Bitmap doInBackground(String... urls) {
                try {
                    URL imageUrl = new URL(urls[0]);
                    InputStream inputStream = imageUrl.openStream();
                    return BitmapFactory.decodeStream(inputStream);
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                }
            }

            @Override
            protected void onPostExecute(Bitmap result) {
                if (result != null) {
                    imageView.setImageBitmap(result);
                }
            }
        }.execute(url);
    }
}