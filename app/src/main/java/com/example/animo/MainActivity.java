package com.example.animo;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Vérification auth
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }

        // Initialisation des cartes
        setupCard(R.id.card1_container, R.layout.card_front, R.layout.card_back);
        setupCard(R.id.card2_container, R.layout.card_parcours, R.layout.card_parcours_back);

        // Gestion des icônes
        findViewById(R.id.menu_iconr).setOnClickListener(v ->
                startActivity(new Intent(this, MenuActivity.class)));
        findViewById(R.id.profile_icon).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.recherche).setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));
        setupCategoryClickListeners();
        findViewById(R.id.logout_icon).setOnClickListener(v -> logoutUser());
    }
    private void setupCategoryClickListeners() {
        // Récupérer les IDs des images de catégories depuis votre layout
        int[] categoryImageIds = {
                R.id.category_dog,  // Vous devez ajouter ces IDs dans votre XML
                R.id.category_cat,
                R.id.category_bird,
                R.id.category_rabbit,
                R.id.category_hamster
        };

        // Les noms des catégories correspondantes
        final String[] categories = {
                "Chien",
                "Chat",
                "Oiseau",
                "Lapin",
                "Hamster"
        };

        // Assigner les listeners
        for (int i = 0; i < categoryImageIds.length; i++) {
            ImageView categoryImage = findViewById(categoryImageIds[i]);
            final String category = categories[i];

            categoryImage.setOnClickListener(v -> {
                // Lancer ListeAnimauxActivity avec la catégorie sélectionnée
                Intent intent = new Intent(MainActivity.this, ListeAnimauxActivity.class);
                intent.putExtra("category", category);
                startActivity(intent);

                // Animation de clic (optionnelle)
                v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100)
                        .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(100))
                        .start();
            });
        }
    }
    private void logoutUser() {
        new AlertDialog.Builder(this)
                .setTitle("Déconnexion")
                .setMessage("Êtes-vous sûr de vouloir vous déconnecter ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    FirebaseAuth.getInstance().signOut();
                    Intent intent = new Intent(MainActivity.this, WelcomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Non", null)
                .show();
    }
    private void setupCard(int containerId, int frontLayout, int backLayout) {
        FrameLayout container = findViewById(containerId);
        LayoutInflater inflater = LayoutInflater.from(this);

        View frontView = inflater.inflate(frontLayout, container, false);
        View backView = inflater.inflate(backLayout, container, false);

        container.addView(frontView);
        container.setTag(new CardState(frontView, backView, true));

        container.setOnClickListener(v -> flipCard(container));
    }

    private void flipCard(FrameLayout container) {
        CardState state = (CardState) container.getTag();
        Animation flipOut = AnimationUtils.loadAnimation(this, R.anim.flip_out);
        Animation flipIn = AnimationUtils.loadAnimation(this, R.anim.flip_in);

        flipOut.setAnimationListener(new Animation.AnimationListener() {
            @Override public void onAnimationStart(Animation animation) {}

            @Override
            public void onAnimationEnd(Animation animation) {
                container.removeAllViews();
                if (state.isFront) {
                    container.addView(state.backView);
                } else {
                    container.addView(state.frontView);
                }
                container.startAnimation(flipIn);
                state.isFront = !state.isFront;
            }

            @Override public void onAnimationRepeat(Animation animation) {}
        });

        container.startAnimation(flipOut);
    }

    private static class CardState {
        View frontView;
        View backView;
        boolean isFront;

        CardState(View front, View back, boolean isFront) {
            this.frontView = front;
            this.backView = back;
            this.isFront = isFront;
        }
    }
}