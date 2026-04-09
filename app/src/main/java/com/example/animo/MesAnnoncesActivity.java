package com.example.animo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.animo.R;
import com.example.animo.AnnonceAdapter;
import com.example.animo.Annonce;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MesAnnoncesActivity extends AppCompatActivity implements AnnonceAdapter.OnAnnonceClickListener {

    private RecyclerView recyclerView;
    private AnnonceAdapter adapter;
    private DatabaseReference annoncesRef;
    private FirebaseAuth mAuth;
    private List<Annonce> annonces = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mes_annonces);

        mAuth = FirebaseAuth.getInstance();
        annoncesRef = FirebaseDatabase.getInstance().getReference("annonces");

        recyclerView = findViewById(R.id.recycler_mes_annonces);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AnnonceAdapter(annonces, this);
        recyclerView.setAdapter(adapter);

        chargerMesAnnonces();
    }

    private void chargerMesAnnonces() {
        String userId = mAuth.getCurrentUser().getUid();

        Query query = annoncesRef.orderByChild("userId").equalTo(userId);

        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                annonces.clear();
                for (DataSnapshot annonceSnapshot : snapshot.getChildren()) {
                    Annonce annonce = annonceSnapshot.getValue(Annonce.class);
                    if (annonce != null) {
                        annonce.setId(annonceSnapshot.getKey());
                        annonces.add(annonce);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MesAnnoncesActivity.this,
                        "Erreur de chargement: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onModifyClick(Annonce annonce) {
        Intent intent = new Intent(this, ModifierAnnonceActivity.class);
        intent.putExtra("annonce_id", annonce.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Annonce annonce) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Voulez-vous vraiment supprimer cette annonce ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    supprimerAnnonce(annonce.getId());
                })
                .setNegativeButton("Non", null)
                .show();
    }

    private void supprimerAnnonce(String annonceId) {
        annoncesRef.child(annonceId).removeValue()
                .addOnSuccessListener(aVoid -> Toast.makeText(this,
                        "Annonce supprimée avec succès", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Erreur lors de la suppression: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}