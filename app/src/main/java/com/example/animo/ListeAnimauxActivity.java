package com.example.animo;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ListeAnimauxActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AnimalAdapter animalAdapter;
    private List<Animal> animalList;
    private DatabaseReference databaseReference;
    private String selectedCategory = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_animaux);

        // Récupérer la catégorie sélectionnée (si elle existe)
        selectedCategory = getIntent().getStringExtra("category");

        recyclerView = findViewById(R.id.recyclerViewAnimaux);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        animalList = new ArrayList<>();
        animalAdapter = new AnimalAdapter(this, animalList);
        recyclerView.setAdapter(animalAdapter);

        databaseReference = FirebaseDatabase.getInstance().getReference("annonces");

        loadAnimals();
    }

    private void loadAnimals() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                animalList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Animal animal = postSnapshot.getValue(Animal.class);
                    if (animal != null) {
                        animal.setId(postSnapshot.getKey());
                        if (animal.getUserId() == null) {
                            animal.setUserId(postSnapshot.child("userId").getValue(String.class));
                        }
                        // Si une catégorie est sélectionnée, filtrer les animaux
                        if (selectedCategory == null || selectedCategory.equalsIgnoreCase(animal.getEspece())) {
                            animalList.add(animal);
                        }
                    }
                }

                if (animalList.isEmpty() && selectedCategory != null) {
                    Toast.makeText(ListeAnimauxActivity.this,
                            "Aucun animal trouvé dans la catégorie " + selectedCategory,
                            Toast.LENGTH_SHORT).show();
                }

                animalAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ListeAnimauxActivity.this, "Erreur: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}