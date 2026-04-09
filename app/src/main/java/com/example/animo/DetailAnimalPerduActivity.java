package com.example.animo;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class DetailAnimalPerduActivity extends AppCompatActivity {

    private ImageView imageViewDetail;
    private TextView textViewNomDetail, textViewEspeceDetail, textViewVilleDetail,
            textViewDateDetail, textViewDescriptionDetail, textViewContactDetail;
    private DatabaseReference animalRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_animal_perdu);

        // Initialisation des vues
        initViews();

        // Récupérer l'ID de l'animal depuis l'intent
        String animalId = getIntent().getStringExtra("animal_id");
        if (animalId == null || animalId.isEmpty()) {
            Toast.makeText(this, "Animal introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialisation Firebase
        animalRef = FirebaseDatabase.getInstance().getReference("animaux_perdus").child(animalId);

        // Charger les détails de l'animal
        loadAnimalDetails();
    }

    private void initViews() {
        imageViewDetail = findViewById(R.id.imageViewDetail);
        textViewNomDetail = findViewById(R.id.textViewNomDetail);
        textViewEspeceDetail = findViewById(R.id.textViewEspeceDetail);
        textViewVilleDetail = findViewById(R.id.textViewVilleDetail);
        textViewDateDetail = findViewById(R.id.textViewDateDetail);
        textViewDescriptionDetail = findViewById(R.id.textViewDescriptionDetail);
        textViewContactDetail = findViewById(R.id.textViewContactDetail);
    }

    private void loadAnimalDetails() {
        animalRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    // Debug: Affiche les données brutes
                    Log.d("FirebaseDetail", "Données: " + snapshot.getValue());

                    // Gestion spéciale pour le champ mal orthographié "especc"
                    String espece = snapshot.hasChild("especc")
                            ? snapshot.child("especc").getValue(String.class)
                            : "Espèce inconnue";

                    // Chargement de l'image avec Glide
                    String imageUrl = snapshot.child("imageUrl").getValue(String.class);
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(DetailAnimalPerduActivity.this)
                                .load(imageUrl)
                                .placeholder(R.drawable.placeholder_image)
                                .error(R.drawable.placeholder_error)
                                .into(imageViewDetail);
                    }

                    // Affichage des informations
                    textViewNomDetail.setText(snapshot.child("nom").getValue(String.class));
                    textViewEspeceDetail.setText(String.format("%s • %s",
                            espece,
                            snapshot.child("genre").getValue(String.class)));

                    textViewVilleDetail.setText(snapshot.child("ville").getValue(String.class));
                    textViewDateDetail.setText(String.format("Perdu le %s",
                            snapshot.child("dateDisparition").getValue(String.class)));

                    textViewDescriptionDetail.setText(snapshot.child("description").getValue(String.class));
                    textViewContactDetail.setText(String.format("Contact: %s",
                            snapshot.child("telephone").getValue(String.class)));
                } else {
                    Toast.makeText(DetailAnimalPerduActivity.this,
                            "Animal introuvable",
                            Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DetailAnimalPerduActivity.this,
                        "Erreur de chargement: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}