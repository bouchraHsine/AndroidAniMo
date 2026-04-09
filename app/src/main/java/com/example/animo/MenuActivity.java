package com.example.animo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        LinearLayout publierAnnonce = findViewById(R.id.publier_annonce);
        publierAnnonce.setOnClickListener(v -> {
            startActivity(new Intent(MenuActivity.this, PublierAnnonceActivity.class));
        });
        LinearLayout adopterAnimal = findViewById(R.id.adopter_animal);
        adopterAnimal.setOnClickListener(v -> {
            startActivity(new Intent(MenuActivity.this, FormulaireActivity.class));
        });
        LinearLayout animalPerdu = findViewById(R.id.animal_perdu);
        animalPerdu.setOnClickListener(v -> {
            // Remplacez MainActivity par votre activité cible
            Intent intent = new Intent(MenuActivity.this, ListeAnimeauxPerduActivity.class);
            startActivity(intent);
        });
        LinearLayout messagesLayout = findViewById(R.id.messages_layout);
        messagesLayout.setOnClickListener(v -> {
            startActivity(new Intent(this, MessagesListActivity.class));
        });
        LinearLayout mesFavoris = findViewById(R.id.mes_favoris);
        mesFavoris.setOnClickListener(v -> {
            if (FirebaseAuth.getInstance().getCurrentUser() == null) {
                Toast.makeText(this, "Veuillez vous connecter", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(MenuActivity.this, FavorisActivity.class));
        });
        LinearLayout demandesLayout = findViewById(R.id.demandes_layout); // Assurez-vous d'avoir cet ID dans votre XML
        demandesLayout.setOnClickListener(v -> {
            if (FirebaseAuth.getInstance().getCurrentUser() == null) {
                Toast.makeText(this, "Veuillez vous connecter", Toast.LENGTH_SHORT).show();
                return;
            }
            startActivity(new Intent(MenuActivity.this, DemandesActivity.class));
        });
    }
}