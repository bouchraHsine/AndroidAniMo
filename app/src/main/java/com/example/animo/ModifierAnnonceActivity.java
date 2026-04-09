package com.example.animo;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.animo.R;
import com.example.animo.Annonce;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.*;

public class ModifierAnnonceActivity extends AppCompatActivity {

    // UI Components
    private EditText editNom, editNaissance, editDescription;
    private Spinner spinnerEspece;
    private CheckBox checkMale, checkFemale, checkEnfants, checkChats, checkChiens;
    private ImageView imagePreview;
    private Button btnPhoto, btnEnregistrer;

    // Firebase
    private DatabaseReference annonceRef;
    private String annonceId;
    private FirebaseAuth mAuth;

    // Cloudinary
    private Uri imageUri;
    private String currentImageUrl;

    // Data
    private final String[] especes = {"Chat", "Chien", "Oiseau", "Lapin", "Hamster"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modifier_annonce);

        // Initialiser Cloudinary
        initCloudinary();

        // Initialiser Firebase
        mAuth = FirebaseAuth.getInstance();
        annonceRef = FirebaseDatabase.getInstance().getReference("annonces");

        // Initialiser les vues
        initViews();

        // Configurer le spinner
        setupSpinner();

        // Récupérer l'ID de l'annonce
        annonceId = getIntent().getStringExtra("annonce_id");
        if (annonceId == null) {
            Toast.makeText(this, "Annonce introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Charger les données existantes
        loadAnnonceData();

        // Configurer les listeners
        setupListeners();
    }

    private void initCloudinary() {
        try {
            Map config = new HashMap();
            config.put("cloud_name", getString(R.string.cloudinary_cloud_name));
            config.put("api_key", getString(R.string.cloudinary_api_key));
            config.put("api_secret", getString(R.string.cloudinary_api_secret));
            MediaManager.init(this, config);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erreur initialisation Cloudinary", Toast.LENGTH_SHORT).show();
        }
    }

    private void initViews() {
        editNom = findViewById(R.id.editNom);
        spinnerEspece = findViewById(R.id.spinnerEspece);
        editNaissance = findViewById(R.id.editNaissance);
        checkMale = findViewById(R.id.checkMale);
        checkFemale = findViewById(R.id.checkFemale);
        checkEnfants = findViewById(R.id.checkEnfants);
        checkChats = findViewById(R.id.checkChats);
        checkChiens = findViewById(R.id.checkChiens);
        editDescription = findViewById(R.id.editDescription);
        imagePreview = findViewById(R.id.imagePreview);
        btnPhoto = findViewById(R.id.btnPhoto);
        btnEnregistrer = findViewById(R.id.submitAnnonce);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, especes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEspece.setAdapter(adapter);
    }

    private void loadAnnonceData() {
        annonceRef.child(annonceId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    Annonce annonce = snapshot.getValue(Annonce.class);
                    if (annonce != null) {
                        // Remplir les champs
                        editNom.setText(annonce.getNom());
                        setSpinnerSelection(annonce.getEspece());
                        editNaissance.setText(annonce.getNaissance());
                        setGenreCheckboxes(annonce.getGenre());
                        editDescription.setText(annonce.getDescription());
                        setIncompatibilities(annonce.getIncompatibilities());

                        // Charger l'image depuis Cloudinary
                        currentImageUrl = annonce.getImageUrl();
                        if (currentImageUrl != null) {
                            Glide.with(ModifierAnnonceActivity.this)
                                    .load(currentImageUrl)
                                    .into(imagePreview);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ModifierAnnonceActivity.this,
                        "Erreur: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setSpinnerSelection(String espece) {
        for (int i = 0; i < especes.length; i++) {
            if (especes[i].equalsIgnoreCase(espece)) {
                spinnerEspece.setSelection(i);
                break;
            }
        }
    }

    private void setGenreCheckboxes(String genre) {
        if (genre != null) {
            if (genre.equalsIgnoreCase("Male")) {
                checkMale.setChecked(true);
            } else {
                checkFemale.setChecked(true);
            }
        }
    }

    private void setIncompatibilities(Map<String, Boolean> incompatibilities) {
        if (incompatibilities != null) {
            checkEnfants.setChecked(Boolean.TRUE.equals(incompatibilities.get("enfants")));
            checkChats.setChecked(Boolean.TRUE.equals(incompatibilities.get("chats")));
            checkChiens.setChecked(Boolean.TRUE.equals(incompatibilities.get("chiens")));
        }
    }

    private void setupListeners() {
        // DatePicker
        editNaissance.setOnClickListener(v -> showDatePickerDialog());

        // Bouton photo
        btnPhoto.setOnClickListener(v -> openImageChooser());

        // CheckBox exclusifs
        checkMale.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) checkFemale.setChecked(false);
        });

        checkFemale.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) checkMale.setChecked(false);
        });

        // Bouton enregistrer
        btnEnregistrer.setOnClickListener(v -> updateAnnonce());
    }

    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String date = dayOfMonth + "/" + (month + 1) + "/" + year;
                    editNaissance.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void openImageChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, 1);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            imagePreview.setImageURI(imageUri);
        }
    }

    private void updateAnnonce() {
        // Validation
        String nom = editNom.getText().toString().trim();
        String espece = spinnerEspece.getSelectedItem().toString();
        String naissance = editNaissance.getText().toString().trim();
        String genre = checkMale.isChecked() ? "Male" : "Female";
        String description = editDescription.getText().toString().trim();

        if (nom.isEmpty() || naissance.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUri != null) {
            uploadImageToCloudinary();
        } else {
            saveAnnonceData(currentImageUrl);
        }
    }

    private void uploadImageToCloudinary() {
        ProgressDialog progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Téléchargement de l'image...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        MediaManager.get().upload(imageUri)
                .option("public_id", "annonces/" + annonceId)
                .option("overwrite", true)
                .dispatch();
    }

    private void saveAnnonceData(String imageUrl) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("nom", editNom.getText().toString().trim());
        updates.put("espece", spinnerEspece.getSelectedItem().toString());
        updates.put("naissance", editNaissance.getText().toString().trim());
        updates.put("genre", checkMale.isChecked() ? "Male" : "Female");
        updates.put("description", editDescription.getText().toString().trim());

        if (imageUrl != null) {
            updates.put("imageUrl", imageUrl);
        }

        Map<String, Boolean> incompatibilities = new HashMap<>();
        incompatibilities.put("enfants", checkEnfants.isChecked());
        incompatibilities.put("chats", checkChats.isChecked());
        incompatibilities.put("chiens", checkChiens.isChecked());
        updates.put("incompatibilities", incompatibilities);

        annonceRef.child(annonceId).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(ModifierAnnonceActivity.this,
                            "Annonce mise à jour avec succès", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ModifierAnnonceActivity.this,
                            "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}