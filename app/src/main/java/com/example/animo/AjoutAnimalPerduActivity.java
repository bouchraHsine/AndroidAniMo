package com.example.animo;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AjoutAnimalPerduActivity extends AppCompatActivity {

    private Spinner spinnerEspece;
    private EditText editDateDisparition, editTelephone, editVille, editDescription;
    private CheckBox checkMale, checkFemale;
    private Button btnPhoto, btnPublier;
    private ImageView imagePreview;

    private Uri imageUri;
    private final int PICK_IMAGE_REQUEST = 1;
    private DatabaseReference animauxPerdusRef;
    private Calendar calendar;
    private boolean isCloudinaryInitialized = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perdu);

        // Initialisation Firebase
        animauxPerdusRef = FirebaseDatabase.getInstance().getReference("animaux_perdus");

        // Initialisation Cloudinary
        initCloudinary();

        // Initialisation des vues
        initViews();

        // Configuration du Spinner
        setupSpinner();

        // Configuration du DatePicker
        setupDatePicker();

        // Configuration des CheckBox
        setupCheckBoxes();

        // Configuration des boutons
        setupButtons();
    }

    private void initCloudinary() {
        try {
            String cloudName = getString(R.string.cloudinary_cloud_name);
            String apiKey = getString(R.string.cloudinary_api_key);
            String apiSecret = getString(R.string.cloudinary_api_secret);

            Map config = new HashMap();
            config.put("cloud_name", cloudName);
            config.put("api_key", apiKey);
            config.put("api_secret", apiSecret);

            MediaManager.init(this, config);
            isCloudinaryInitialized = true;
            Log.d("Cloudinary", "Initialisation réussie");
        } catch (Exception e) {
            Log.e("Cloudinary", "Erreur d'initialisation", e);
            Toast.makeText(this, "Erreur configuration Cloudinary", Toast.LENGTH_LONG).show();
        }
    }

    private void initViews() {
        spinnerEspece = findViewById(R.id.spinnerEspece);
        editDateDisparition = findViewById(R.id.editNaissance);
        editTelephone = findViewById(R.id.editTelephone);
        editVille = findViewById(R.id.editVille);
        editDescription = findViewById(R.id.editDescription);
        checkMale = findViewById(R.id.checkMale);
        checkFemale = findViewById(R.id.checkFemale);
        btnPhoto = findViewById(R.id.btnPhoto);
        btnPublier = findViewById(R.id.submitAnnonce);
        imagePreview = findViewById(R.id.imagePreview);
        calendar = Calendar.getInstance();
    }

    private void setupSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.especes_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEspece.setAdapter(adapter);
    }

    private void setupDatePicker() {
        DatePickerDialog.OnDateSetListener dateListener = (view, year, month, day) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, day);
            updateDateLabel();
        };

        editDateDisparition.setOnClickListener(v -> new DatePickerDialog(
                AjoutAnimalPerduActivity.this,
                dateListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show());
    }

    private void updateDateLabel() {
        String format = "dd/MM/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.FRANCE);
        editDateDisparition.setText(sdf.format(calendar.getTime()));
    }

    private void setupCheckBoxes() {
        checkMale.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) checkFemale.setChecked(false);
        });

        checkFemale.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) checkMale.setChecked(false);
        });
    }

    private void setupButtons() {
        btnPhoto.setOnClickListener(v -> openImageChooser());
        btnPublier.setOnClickListener(v -> {
            if (validateForm()) {
                if (imageUri != null) {
                    uploadImageToCloudinary();
                } else {
                    saveAnimalToFirebase(null);
                }
            }
        });
    }

    private void openImageChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            imagePreview.setImageURI(imageUri);
            imagePreview.setVisibility(View.VISIBLE);
        }
    }

    private boolean validateForm() {
        if (spinnerEspece.getSelectedItemPosition() == 0) {
            showError("Veuillez sélectionner une espèce");
            return false;
        }

        if (editDateDisparition.getText().toString().trim().isEmpty()) {
            showError("Veuillez sélectionner une date");
            return false;
        }

        if (!checkMale.isChecked() && !checkFemale.isChecked()) {
            showError("Veuillez sélectionner un genre");
            return false;
        }

        if (editTelephone.getText().toString().trim().isEmpty()) {
            showError("Veuillez entrer un numéro de téléphone");
            return false;
        }

        if (editVille.getText().toString().trim().isEmpty()) {
            showError("Veuillez entrer une ville");
            return false;
        }

        if (editDescription.getText().toString().trim().isEmpty()) {
            showError("Veuillez entrer une description");
            return false;
        }

        return true;
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void uploadImageToCloudinary() {
        if (!isCloudinaryInitialized) {
            Toast.makeText(this, "Cloudinary non configuré", Toast.LENGTH_SHORT).show();
            return;
        }

        btnPublier.setEnabled(false);
        Toast.makeText(this, "Envoi de l'image...", Toast.LENGTH_SHORT).show();

        MediaManager.get().upload(imageUri)
                .option("folder", "animaux_perdus")
                .option("public_id", "animal_" + System.currentTimeMillis())
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {
                        Log.d("Cloudinary", "Upload démarré");
                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {
                        Log.d("Cloudinary", "Progression: " + bytes + "/" + totalBytes);
                    }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        Log.d("Cloudinary", "Upload réussi: " + resultData);
                        String imageUrl = (String) resultData.get("secure_url");
                        if (imageUrl == null) imageUrl = (String) resultData.get("url");
                        saveAnimalToFirebase(imageUrl);
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        Log.e("Cloudinary", "Erreur: " + error.getDescription());
                        btnPublier.setEnabled(true);
                        Toast.makeText(AjoutAnimalPerduActivity.this,
                                "Échec de l'envoi: " + error.getDescription(),
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {
                        Log.d("Cloudinary", "Nouvelle tentative...");
                    }
                })
                .dispatch();
    }

    private void saveAnimalToFirebase(String imageUrl) {
        String animalId = animauxPerdusRef.push().getKey();
        String espece = spinnerEspece.getSelectedItem().toString();
        String date = editDateDisparition.getText().toString();
        String telephone = editTelephone.getText().toString();
        String ville = editVille.getText().toString();
        String description = editDescription.getText().toString();
        String genre = checkMale.isChecked() ? "Mâle" : "Femelle";
        long timestamp = System.currentTimeMillis();

        AnimalPerdu animal = new AnimalPerdu();
        animal.setId(animalId);
        animal.setEspece(espece);
        animal.setDateDisparition(date);
        animal.setTelephone(telephone);
        animal.setVille(ville);
        animal.setDescription(description);
        animal.setGenre(genre);
        animal.setImageUrl(imageUrl);
        animal.setTimestamp(timestamp);

        animauxPerdusRef.child(animalId).setValue(animal)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(AjoutAnimalPerduActivity.this,
                                "Annonce publiée avec succès",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(AjoutAnimalPerduActivity.this,
                                "Erreur de publication",
                                Toast.LENGTH_SHORT).show();
                    }
                    btnPublier.setEnabled(true);
                });
    }
}