package com.example.animo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ListeAnimeauxPerduActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private AnimalPerduAdapter adapter;
    private List<AnimalPerdu> animauxList;
    private DatabaseReference animauxRef;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private TextView textEmptyView;
    private FloatingActionButton fabAjouter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_liste_animaux_perdus);

        initViews();
        setupFirebase();
        setupAdapter();
        setupSwipeRefresh();
        setupFloatingActionButton();
        loadAnimauxPerdus();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        progressBar = findViewById(R.id.progressBar);
        textEmptyView = findViewById(R.id.textEmptyView);
        fabAjouter = findViewById(R.id.fabAjouter);
    }

    private void setupFirebase() {
        animauxRef = FirebaseDatabase.getInstance().getReference("animaux_perdus");
        Log.d("FirebaseRef", "Référence: " + animauxRef.toString());
    }

    private void setupAdapter() {
        animauxList = new ArrayList<>();
        adapter = new AnimalPerduAdapter(this, animauxList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(animal -> {
            Intent intent = new Intent(this, DetailAnimalPerduActivity.class);
            intent.putExtra("animal_id", animal.getId());
            startActivity(intent);
        });
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setColorSchemeResources(
                android.R.color.holo_blue_bright,
                android.R.color.holo_green_light,
                android.R.color.holo_orange_light);

        swipeRefreshLayout.setOnRefreshListener(() -> {
            loadAnimauxPerdus();
            swipeRefreshLayout.setRefreshing(false);
        });
    }

    private void setupFloatingActionButton() {
        fabAjouter.setOnClickListener(v -> {
            startActivity(new Intent(this, AjoutAnimalPerduActivity.class));
        });
    }

    private void loadAnimauxPerdus() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        textEmptyView.setVisibility(View.GONE);

        animauxRef.orderByChild("timestamp").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                animauxList.clear();
                Log.d("FirebaseData", "Nombre d'entrées: " + snapshot.getChildrenCount());

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    try {
                        AnimalPerdu animal = dataSnapshot.getValue(AnimalPerdu.class);
                        if (animal != null) {
                            // Correction pour le champ mal orthographié
                            if (dataSnapshot.hasChild("especc")) {
                                animal.setEspece(dataSnapshot.child("especc").getValue(String.class));
                            }
                            animal.setId(dataSnapshot.getKey());
                            animauxList.add(animal);
                            Log.d("AnimalLoaded", animal.toString());
                        }
                    } catch (Exception e) {
                        Log.e("FirebaseError", "Erreur parsing: " + e.getMessage());
                    }
                }

                if (animauxList.isEmpty()) {
                    textEmptyView.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                } else {
                    // Tri par date (plus récent en premier)
                    Collections.sort(animauxList, (a1, a2) -> Long.compare(a2.getTimestamp(), a1.getTimestamp()));
                    adapter.notifyDataSetChanged();
                    recyclerView.setVisibility(View.VISIBLE);
                }
                progressBar.setVisibility(View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                textEmptyView.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
                Log.e("FirebaseError", "Erreur: " + error.getMessage());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAnimauxPerdus();
    }
}