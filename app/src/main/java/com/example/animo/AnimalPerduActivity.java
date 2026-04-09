package com.example.animo;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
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

public class AnimalPerduActivity extends AppCompatActivity {

    private Spinner spinnerEspece;
    private EditText editNaissance, editTelephone, editVille, editDescription;
    private CheckBox checkMale, checkFemale;
    private Button btnPhoto, submitAnnonce;
    private ImageView imagePreview;

    private Uri imageUri;
    private final int PICK_IMAGE_REQUEST = 1;

    private DatabaseReference databaseReference;
    private Calendar calendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perdu);

        // Initialiser Firebase
        databaseReference = FirebaseDatabase.getInstance().getReference("annonces");

        // Initialiser Cloudinary (à faire une seule fois dans votre Application class)
        try {
            MediaManager.init(this);
        } catch (IllegalStateException e) {
            // Déjà initialisé
        }

        // Initialiser les vues
        spinnerEspece = findViewById(R.id.spinnerEspece);
        editNaissance = findViewById(R.id.editNaissance);
        editTelephone = findViewById(R.id.editTelephone);
        editVille = findViewById(R.id.editVille);
        editDescription = findViewById(R.id.editDescription);
        checkMale = findViewById(R.id.checkMale);
        checkFemale = findViewById(R.id.checkFemale);
        btnPhoto = findViewById(R.id.btnPhoto);
        submitAnnonce = findViewById(R.id.submitAnnonce);
        imagePreview = findViewById(R.id.imagePreview);

        // Configurer le spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.especes_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEspece.setAdapter(adapter);

        // Configurer le date picker
        calendar = Calendar.getInstance();
        DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int day) {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, day);
                updateLabel();
            }
        };

        editNaissance.setOnClickListener(v -> new DatePickerDialog(AnimalPerduActivity.this, date,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show());

        // Configurer les checkboxes pour être exclusives
        checkMale.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) checkFemale.setChecked(false);
        });

        checkFemale.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) checkMale.setChecked(false);
        });

        // Bouton pour choisir une photo
        btnPhoto.setOnClickListener(v -> openFileChooser());

        // Bouton pour publier l'annonce
        submitAnnonce.setOnClickListener(v -> publierAnnonce());
    }

    private void updateLabel() {
        String format = "dd/MM/yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.FRANCE);
        editNaissance.setText(sdf.format(calendar.getTime()));
    }

    private void openFileChooser() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            imageUri = data.getData();
            imagePreview.setImageURI(imageUri);
        }
    }

    private void publierAnnonce() {
        // Vérifier que tous les champs sont remplis
        if (spinnerEspece.getSelectedItem() == null ||
                editNaissance.getText().toString().isEmpty() ||
                (!checkMale.isChecked() && !checkFemale.isChecked()) ||
                editTelephone.getText().toString().isEmpty() ||
                editVille.getText().toString().isEmpty() ||
                editDescription.getText().toString().isEmpty() ||
                imageUri == null) {

            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // Uploader l'image sur Cloudinary
        uploadImageToCloudinary();
    }

    private void uploadImageToCloudinary() {
        MediaManager.get().upload(imageUri)
                .option("folder", "animaux")
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {
                        // Upload commencé
                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {
                        // Progression de l'upload
                    }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        // Image uploadée avec succès, récupérer l'URL
                        String imageUrl = (String) resultData.get("url");
                        // Enregistrer les données dans Firebase
                        saveDataToFirebase(imageUrl);
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        Toast.makeText(AnimalPerduActivity.this,
                                "Erreur lors de l'upload de l'image: " + error.getDescription(),
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {
                        // Nécessite une nouvelle tentative
                    }
                })
                .dispatch();
    }

    private void saveDataToFirebase(String imageUrl) {
        // Créer un ID unique pour l'annonce
        String annonceId = databaseReference.push().getKey();

        // Récupérer les valeurs des champs
        String espece = spinnerEspece.getSelectedItem().toString();
        String date = editNaissance.getText().toString();
        String genre = checkMale.isChecked() ? "Mâle" : "Femelle";
        String telephone = editTelephone.getText().toString();
        String ville = editVille.getText().toString();
        String description = editDescription.getText().toString();

        // Créer un objet Annonce
        Map<String, Object> annonce = new HashMap<>();
        annonce.put("id", annonceId);
        annonce.put("espece", espece);
        annonce.put("date", date);
        annonce.put("genre", genre);
        annonce.put("telephone", telephone);
        annonce.put("ville", ville);
        annonce.put("description", description);
        annonce.put("imageUrl", imageUrl);
        annonce.put("timestamp", System.currentTimeMillis());

        // Enregistrer dans Firebase
        if (annonceId != null) {
            databaseReference.child(annonceId).setValue(annonce)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(AnimalPerduActivity.this,
                                    "Annonce publiée avec succès", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(AnimalPerduActivity.this,
                                    "Erreur: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }
}