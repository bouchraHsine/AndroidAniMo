package com.example.animo;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class PublierAnnonceActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private static final int PERMISSION_REQUEST_CODE = 2;

    private ImageView imagePreview;
    private Bitmap selectedBitmap;
    private Spinner spinnerEspece;
    private CheckBox checkMale, checkFemale;
    private CheckBox checkEnfants, checkChats, checkChiens;
    private EditText editNom, editNaissance, editDescription;

    private DatabaseReference databaseReference;
    private String imageUrl = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_publier_annonce);

        // Initialisation Cloudinary
        try {
            Map<String, String> config = new HashMap<>();
            config.put("cloud_name", getString(R.string.cloudinary_cloud_name));
            config.put("api_key", getString(R.string.cloudinary_api_key));
            config.put("api_secret", getString(R.string.cloudinary_api_secret));

            MediaManager.init(this, config);

        } catch (Exception e) {
            Toast.makeText(this, "Erreur d'initialisation Cloudinary", Toast.LENGTH_SHORT).show();
            Log.e("CloudinaryInit", e.getMessage());
        }

        // Initialisation Firebase Database
        databaseReference = FirebaseDatabase.getInstance().getReference("annonces");

        // Initialisation des vues et autres configurations (inchangé)
        initViews();
        setupSpinner();
        setupCheckBoxes();
        setupDatePicker();
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            Toast.makeText(this, "Vous devez être connecté", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        findViewById(R.id.btnPhoto).setOnClickListener(v -> checkPermissions());
        findViewById(R.id.submitAnnonce).setOnClickListener(v -> submitAnnonce());
    }

    private void initViews() {
        imagePreview = findViewById(R.id.imagePreview);
        spinnerEspece = findViewById(R.id.spinnerEspece);
        checkMale = findViewById(R.id.checkMale);
        checkFemale = findViewById(R.id.checkFemale);
        checkEnfants = findViewById(R.id.checkEnfants);
        checkChats = findViewById(R.id.checkChats);
        checkChiens = findViewById(R.id.checkChiens);
        editNom = findViewById(R.id.editNom);
        editNaissance = findViewById(R.id.editNaissance);
        editDescription = findViewById(R.id.editDescription);
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.especes_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEspece.setAdapter(adapter);
    }

    private void setupCheckBoxes() {
        // Par défaut : Mâle coché
        checkMale.setChecked(true);

        // Listener pour CheckBox Mâle
        checkMale.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkFemale.setChecked(false); // Décoche Femelle si Mâle est coché
            } else if (!checkFemale.isChecked()) {
                // Empêche de décocher les deux
                checkMale.setChecked(true);
            }
        });

        // Listener pour CheckBox Femelle
        checkFemale.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                checkMale.setChecked(false); // Décoche Mâle si Femelle est coché
            } else if (!checkMale.isChecked()) {
                // Empêche de décocher les deux
                checkFemale.setChecked(true);
            }
        });
    }

    private void setupDatePicker() {
        editNaissance.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String selectedDate = selectedDay + "/" + (selectedMonth + 1) + "/" + selectedYear;
                        editNaissance.setText(selectedDate);
                    },
                    year, month, day);
            datePickerDialog.show();
        });
    }

    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_CODE);
        } else {
            openImageChooser();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openImageChooser();
            } else {
                Toast.makeText(this, "Permission refusée", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openImageChooser() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Sélectionner une image"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                // Vérification du type MIME
                String mimeType = getContentResolver().getType(imageUri);
                if (mimeType != null && mimeType.startsWith("image/")) {
                    selectedBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                    imagePreview.setImageBitmap(selectedBitmap);
                } else {
                    Toast.makeText(this, "Veuillez sélectionner une image valide", Toast.LENGTH_SHORT).show();
                }
            } catch (IOException e) {
                Toast.makeText(this, "Erreur de chargement: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void submitAnnonce() {
        // Validation des champs
        if (selectedBitmap == null) {
            Toast.makeText(this, "Veuillez sélectionner une photo", Toast.LENGTH_SHORT).show();
            return;
        }

        String nom = editNom.getText().toString().trim();
        if (nom.isEmpty()) {
            editNom.setError("Veuillez entrer un nom");
            return;
        }

        // Désactiver le bouton pendant l'upload
        findViewById(R.id.submitAnnonce).setEnabled(false);
        Toast.makeText(this, "Publication en cours...", Toast.LENGTH_SHORT).show();

        // Upload de l'image puis des données
        uploadImageToCloudinary();
    }

    private void uploadImageToCloudinary() {
        if (selectedBitmap == null) {
            Toast.makeText(this, "Aucune image sélectionnée", Toast.LENGTH_SHORT).show();
            return;
        }

        // Conversion du Bitmap en byte[]
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        selectedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        byte[] imageData = baos.toByteArray();

        // Upload vers Cloudinary
        MediaManager.get().upload(imageData)
                .option("folder", "annonces_pets")
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {
                        Toast.makeText(PublierAnnonceActivity.this, "Upload en cours...", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {
                        // Optionnel : afficher la progression
                    }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        imageUrl = (String) resultData.get("url");
                        saveAnnonceToDatabase(); // Sauvegarde dans Firestore après upload réussi
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        Toast.makeText(PublierAnnonceActivity.this, "Échec upload: " + error.getDescription(), Toast.LENGTH_LONG).show();
                        Log.e("CloudinaryError", error.getDescription());
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {
                        onError(requestId, error);
                    }
                }).dispatch();
    }

    private void saveAnnonceToDatabase() {
        String espece = spinnerEspece.getSelectedItem().toString();
        String genre = checkMale.isChecked() ? "Mâle" : "Femelle";
        String nom = editNom.getText().toString().trim();
        String naissance = editNaissance.getText().toString().trim();
        String description = editDescription.getText().toString().trim();

        Map<String, Boolean> incompatibilites = new HashMap<>();
        incompatibilites.put("enfants", checkEnfants.isChecked());
        incompatibilites.put("chats", checkChats.isChecked());
        incompatibilites.put("chiens", checkChiens.isChecked());
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getUid();
        Map<String, Object> annonce = new HashMap<>();
        annonce.put("nom", nom);
        annonce.put("espece", espece);
        annonce.put("genre", genre);
        annonce.put("naissance", naissance);
        annonce.put("description", description);
        annonce.put("imageUrl", imageUrl);
        annonce.put("incompatibilites", incompatibilites);
        annonce.put("datePublication", new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date()));
        annonce.put("userId", userId);
        String annonceId = databaseReference.push().getKey();
        if (annonceId != null) {
            databaseReference.child(annonceId).setValue(annonce)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Annonce publiée avec succès!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(PublierAnnonceActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (selectedBitmap != null && !selectedBitmap.isRecycled()) {
            selectedBitmap.recycle();
            selectedBitmap = null;
        }
    }
}