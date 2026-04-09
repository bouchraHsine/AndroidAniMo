package com.example.animo;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class FormulaireActivity extends AppCompatActivity {

    private EditText editPrenom, editEmail, editTelephone, editVille, editExperience;
    private RadioGroup radioGroupEnfants;
    private CheckBox checkMonsieur, checkMadame;
    private CheckBox checkAucunAnimal, checkChien, checkChat, checkOiseau, checkLapinHamster, checkAutreAnimal;
    private CheckBox checkTypeChien, checkTypeChat, checkTypeOiseau, checkTypeLapinHamster;
    private CheckBox checkCalme, checkDynamique, checkSportif, checkUrbain, checkCasanier, checkAventureux, checkNature;
    private Button btnSoumettre;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulaire);

        // Initialiser Firebase Auth et Database
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // Initialiser les vues
        initViews();

        btnSoumettre.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                soumettreFormulaire();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Charger les données existantes quand l'activité démarre
        chargerDonneesExistantes();
    }

    private void initViews() {
        editPrenom = findViewById(R.id.editPrenom);
        editEmail = findViewById(R.id.editEmail);
        editTelephone = findViewById(R.id.editTelephone);
        editVille = findViewById(R.id.editVille);
        editExperience = findViewById(R.id.editExperience);

        // Civilité avec CheckBox (choix unique)
        checkMonsieur = findViewById(R.id.checkMonsieur);
        checkMadame = findViewById(R.id.checkMadame);

        // Gestion du choix unique pour la civilité
        checkMonsieur.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkMadame.setChecked(false);
            }
        });

        checkMadame.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkMonsieur.setChecked(false);
            }
        });

        radioGroupEnfants = findViewById(R.id.radioGroupEnfants);

        checkAucunAnimal = findViewById(R.id.checkAucunAnimal);
        checkChien = findViewById(R.id.checkChien);
        checkChat = findViewById(R.id.checkChat);
        checkOiseau = findViewById(R.id.checkOiseau);
        checkLapinHamster = findViewById(R.id.checkLapinHamster);
        checkAutreAnimal = findViewById(R.id.checkAutreAnimal);

        checkTypeChien = findViewById(R.id.checkTypeChien);
        checkTypeChat = findViewById(R.id.checkTypeChat);
        checkTypeOiseau = findViewById(R.id.checkTypeOiseau);
        checkTypeLapinHamster = findViewById(R.id.checkTypeLapinHamster);

        checkCalme = findViewById(R.id.checkCalme);
        checkDynamique = findViewById(R.id.checkDynamique);
        checkSportif = findViewById(R.id.checkSportif);
        checkUrbain = findViewById(R.id.checkUrbain);
        checkCasanier = findViewById(R.id.checkCasanier);
        checkAventureux = findViewById(R.id.checkAventureux);
        checkNature = findViewById(R.id.checkNature);

        btnSoumettre = findViewById(R.id.btnSoumettre);
    }

    private void soumettreFormulaire() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Vous devez être connecté pour soumettre le formulaire", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();
        String prenom = editPrenom.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String telephone = editTelephone.getText().toString().trim();
        String ville = editVille.getText().toString().trim();
        String experience = editExperience.getText().toString().trim();

        // Récupérer la civilité (avec CheckBox)
        String civilite = "";
        if (checkMonsieur.isChecked()) {
            civilite = "Monsieur";
        } else if (checkMadame.isChecked()) {
            civilite = "Madame";
        }

        // Récupérer les animaux possédés
        Map<String, Boolean> animauxPossedes = new HashMap<>();
        animauxPossedes.put("aucun", checkAucunAnimal.isChecked());
        animauxPossedes.put("chien", checkChien.isChecked());
        animauxPossedes.put("chat", checkChat.isChecked());
        animauxPossedes.put("oiseau", checkOiseau.isChecked());
        animauxPossedes.put("lapin_hamster", checkLapinHamster.isChecked());
        animauxPossedes.put("autre", checkAutreAnimal.isChecked());

        // Récupérer le type d'animal souhaité
        Map<String, Boolean> typeAnimalSouhaite = new HashMap<>();
        typeAnimalSouhaite.put("chien", checkTypeChien.isChecked());
        typeAnimalSouhaite.put("chat", checkTypeChat.isChecked());
        typeAnimalSouhaite.put("oiseau", checkTypeOiseau.isChecked());
        typeAnimalSouhaite.put("lapin_hamster", checkTypeLapinHamster.isChecked());

        // Récupérer la description de la famille
        Map<String, Boolean> famille = new HashMap<>();
        famille.put("calme", checkCalme.isChecked());
        famille.put("dynamique", checkDynamique.isChecked());
        famille.put("sportif", checkSportif.isChecked());
        famille.put("urbain", checkUrbain.isChecked());
        famille.put("casaniere", checkCasanier.isChecked());
        famille.put("aventureux", checkAventureux.isChecked());
        famille.put("nature", checkNature.isChecked());

        // Récupérer la présence d'enfants
        int selectedEnfantsId = radioGroupEnfants.getCheckedRadioButtonId();
        boolean enfants = selectedEnfantsId == R.id.radioEnfantsOui;

        // Créer un objet Formulaire
        Map<String, Object> formulaire = new HashMap<>();
        formulaire.put("userId", userId);
        formulaire.put("civilite", civilite);
        formulaire.put("prenom", prenom);
        formulaire.put("email", email);
        formulaire.put("telephone", telephone);
        formulaire.put("ville", ville);
        formulaire.put("experience", experience);
        formulaire.put("animauxPossedes", animauxPossedes);
        formulaire.put("typeAnimalSouhaite", typeAnimalSouhaite);
        formulaire.put("famille", famille);
        formulaire.put("enfants", enfants);
        formulaire.put("timestamp", System.currentTimeMillis());

        // Enregistrer dans Firebase
        mDatabase.child("formulaires").child(userId).setValue(formulaire)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(FormulaireActivity.this, "Formulaire soumis avec succès!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(FormulaireActivity.this, "Erreur lors de la soumission", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void chargerDonneesExistantes() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        mDatabase.child("formulaires").child(currentUser.getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        if (dataSnapshot.exists()) {
                            Map<String, Object> formulaire = (Map<String, Object>) dataSnapshot.getValue();
                            if (formulaire != null) {
                                // Remplir les champs avec les données existantes
                                remplirFormulaire(formulaire);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Toast.makeText(FormulaireActivity.this, "Erreur de chargement des données", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void remplirFormulaire(Map<String, Object> formulaire) {
        // Civilité
        String civilite = (String) formulaire.get("civilite");
        if ("Monsieur".equals(civilite)) {
            checkMonsieur.setChecked(true);
            checkMadame.setChecked(false);
        } else if ("Madame".equals(civilite)) {
            checkMadame.setChecked(true);
            checkMonsieur.setChecked(false);
        }

        // Champs texte
        editPrenom.setText((String) formulaire.get("prenom"));
        editEmail.setText((String) formulaire.get("email"));
        editTelephone.setText((String) formulaire.get("telephone"));
        editVille.setText((String) formulaire.get("ville"));
        editExperience.setText((String) formulaire.get("experience"));

        // Animaux possédés
        Map<String, Boolean> animauxPossedes = (Map<String, Boolean>) formulaire.get("animauxPossedes");
        if (animauxPossedes != null) {
            checkAucunAnimal.setChecked(Boolean.TRUE.equals(animauxPossedes.get("aucun")));
            checkChien.setChecked(Boolean.TRUE.equals(animauxPossedes.get("chien")));
            checkChat.setChecked(Boolean.TRUE.equals(animauxPossedes.get("chat")));
            checkOiseau.setChecked(Boolean.TRUE.equals(animauxPossedes.get("oiseau")));
            checkLapinHamster.setChecked(Boolean.TRUE.equals(animauxPossedes.get("lapin_hamster")));
            checkAutreAnimal.setChecked(Boolean.TRUE.equals(animauxPossedes.get("autre")));
        }

        // Type animal souhaité
        Map<String, Boolean> typeAnimalSouhaite = (Map<String, Boolean>) formulaire.get("typeAnimalSouhaite");
        if (typeAnimalSouhaite != null) {
            checkTypeChien.setChecked(Boolean.TRUE.equals(typeAnimalSouhaite.get("chien")));
            checkTypeChat.setChecked(Boolean.TRUE.equals(typeAnimalSouhaite.get("chat")));
            checkTypeOiseau.setChecked(Boolean.TRUE.equals(typeAnimalSouhaite.get("oiseau")));
            checkTypeLapinHamster.setChecked(Boolean.TRUE.equals(typeAnimalSouhaite.get("lapin_hamster")));
        }

        // Famille
        Map<String, Boolean> famille = (Map<String, Boolean>) formulaire.get("famille");
        if (famille != null) {
            checkCalme.setChecked(Boolean.TRUE.equals(famille.get("calme")));
            checkDynamique.setChecked(Boolean.TRUE.equals(famille.get("dynamique")));
            checkSportif.setChecked(Boolean.TRUE.equals(famille.get("sportif")));
            checkUrbain.setChecked(Boolean.TRUE.equals(famille.get("urbain")));
            checkCasanier.setChecked(Boolean.TRUE.equals(famille.get("casaniere")));
            checkAventureux.setChecked(Boolean.TRUE.equals(famille.get("aventureux")));
            checkNature.setChecked(Boolean.TRUE.equals(famille.get("nature")));
        }

        // Enfants
        Boolean enfants = (Boolean) formulaire.get("enfants");
        if (enfants != null) {
            if (enfants) {
                radioGroupEnfants.check(R.id.radioEnfantsOui);
            } else {
                radioGroupEnfants.check(R.id.radioEnfantsNon);
            }
        }
    }
}