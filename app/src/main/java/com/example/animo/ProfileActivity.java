package com.example.animo;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        TextView userName = findViewById(R.id.profile_name);
        TextView userEmail = findViewById(R.id.profile_email);
        LinearLayout mesAnnoncesOption = findViewById(R.id.mes_annonces_option);
        mesAnnoncesOption.setOnClickListener(v -> {
            // Vérifier que l'utilisateur est connecté
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                Intent intent = new Intent(ProfileActivity.this, MesAnnoncesActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Veuillez vous connecter", Toast.LENGTH_SHORT).show();
            }
        });
        if (currentUser != null) {
            // Afficher un indicateur de chargement
            ProgressDialog progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Chargement des informations...");
            progressDialog.setCancelable(false);
            progressDialog.show();

            String userId = currentUser.getUid();

            // Référence dynamique basée sur l'ID de l'utilisateur connecté
            mDatabase.child("formulaires").child(userId)
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(DataSnapshot dataSnapshot) {
                            progressDialog.dismiss();

                            if (dataSnapshot.exists()) {
                                // Récupération dynamique des données
                                String prenom = getValueFromSnapshot(dataSnapshot, "prenom");
                                String email = getValueFromSnapshot(dataSnapshot, "email");

                                if (prenom != null && !prenom.isEmpty()) {
                                    userName.setText(prenom);
                                } else {
                                    userName.setText(currentUser.getDisplayName() != null ?
                                            currentUser.getDisplayName() : "Utilisateur");
                                }

                                if (email != null && !email.isEmpty()) {
                                    userEmail.setText(email);
                                } else {
                                    userEmail.setText(currentUser.getEmail());
                                }
                            } else {
                                showDefaultValues(currentUser, userName, userEmail);
                            }
                        }

                        @Override
                        public void onCancelled(DatabaseError databaseError) {
                            progressDialog.dismiss();
                            Log.e("ProfileActivity", "Erreur DB: " + databaseError.getMessage());
                            showDefaultValues(currentUser, userName, userEmail);
                            Toast.makeText(ProfileActivity.this,
                                    "Erreur de chargement des données",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // Non connecté, rediriger vers login
            finish();
            startActivity(new Intent(this, LoginActivity.class));
        }
    }

    private String getValueFromSnapshot(DataSnapshot snapshot, String path) {
        String[] pathSegments = path.split("/");
        DataSnapshot current = snapshot;

        for (String segment : pathSegments) {
            current = current.child(segment);
            if (!current.exists()) {
                return null;
            }
        }
        return current.getValue(String.class);
    }

    private void showDefaultValues(FirebaseUser user, TextView nameView, TextView emailView) {
        if (user.getDisplayName() != null) {
            nameView.setText(user.getDisplayName());
        }
        if (user.getEmail() != null) {
            emailView.setText(user.getEmail());
        }
    }
}