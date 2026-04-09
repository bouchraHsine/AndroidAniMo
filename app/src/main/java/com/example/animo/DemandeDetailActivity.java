package com.example.animo;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class DemandeDetailActivity extends AppCompatActivity {

    private TextView civilite, prenom, email, telephone, ville, experience, enfants;
    private TextView textAnimauxPossedes, textTypeAnimal, textFamille;
    private DatabaseReference formulaireRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demande_detail);

        // Initialiser les vues
        civilite = findViewById(R.id.dialog_civilite);
        prenom = findViewById(R.id.dialog_prenom);
        email = findViewById(R.id.dialog_email);
        telephone = findViewById(R.id.dialog_telephone);
        ville = findViewById(R.id.dialog_ville);
        experience = findViewById(R.id.dialog_experience);
        enfants = findViewById(R.id.dialog_enfants);
        textAnimauxPossedes = findViewById(R.id.textAnimauxPossedes);
        textTypeAnimal = findViewById(R.id.textTypeAnimal);
        textFamille = findViewById(R.id.textFamille);

        String demandeurId = getIntent().getStringExtra("demandeur_id");
        if (demandeurId != null) {
            chargerFormulaireDemandeur(demandeurId);
        }
    }

    private void chargerFormulaireDemandeur(String userId) {
        formulaireRef = FirebaseDatabase.getInstance().getReference("formulaires").child(userId);
        formulaireRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Infos de base
                    civilite.setText(snapshot.child("civilite").getValue(String.class));
                    prenom.setText(snapshot.child("prenom").getValue(String.class));
                    email.setText(snapshot.child("email").getValue(String.class));
                    telephone.setText(snapshot.child("telephone").getValue(String.class));
                    ville.setText(snapshot.child("ville").getValue(String.class));
                    experience.setText(snapshot.child("experience").getValue(String.class));

                    // Enfants
                    boolean hasEnfants = Boolean.TRUE.equals(snapshot.child("enfants").getValue(Boolean.class));
                    enfants.setText(hasEnfants ? "Oui" : "Non");

                    // Animaux possédés (seulement les true)
                    StringBuilder animauxText = new StringBuilder();
                    DataSnapshot animauxPossedes = snapshot.child("animauxPossedes");
                    for (DataSnapshot animal : animauxPossedes.getChildren()) {
                        if (Boolean.TRUE.equals(animal.getValue(Boolean.class))) {
                            if (animauxText.length() > 0) animauxText.append(", ");
                            animauxText.append(animal.getKey());
                        }
                    }
                    textAnimauxPossedes.setText(animauxText.length() > 0 ? animauxText.toString() : "Aucun");

                    // Type animal souhaité (seulement les true)
                    StringBuilder typeAnimalText = new StringBuilder();
                    DataSnapshot typeAnimalSouhaite = snapshot.child("typeAnimalSouhaite");
                    for (DataSnapshot type : typeAnimalSouhaite.getChildren()) {
                        if (Boolean.TRUE.equals(type.getValue(Boolean.class))) {
                            if (typeAnimalText.length() > 0) typeAnimalText.append(", ");
                            typeAnimalText.append(type.getKey());
                        }
                    }
                    textTypeAnimal.setText(typeAnimalText.toString());

                    // Famille (seulement les true)
                    StringBuilder familleText = new StringBuilder();
                    DataSnapshot famille = snapshot.child("famille");
                    for (DataSnapshot item : famille.getChildren()) {
                        if (Boolean.TRUE.equals(item.getValue(Boolean.class))) {
                            if (familleText.length() > 0) familleText.append(", ");
                            familleText.append(item.getKey());
                        }
                    }
                    textFamille.setText(familleText.toString());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DemandeDetailActivity.this, "Erreur de chargement", Toast.LENGTH_SHORT).show();
            }
        });
    }
}