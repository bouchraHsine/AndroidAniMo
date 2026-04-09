package com.example.animo;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdoptionDemandesFragment extends Fragment {

    private RecyclerView recyclerView;
    private AdoptionDemandesAdapter adapter;
    private List<DemandeAdoption> demandeList;
    private DatabaseReference mDatabase;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_adoption_demandes, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewAdoptionDemandes);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        demandeList = new ArrayList<>();
        adapter = new AdoptionDemandesAdapter(getContext(), demandeList);
        recyclerView.setAdapter(adapter);

        mDatabase = FirebaseDatabase.getInstance().getReference();
        loadAdoptionDemandes();

        return view;
    }

    private void loadAdoptionDemandes() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        Log.d("AdoptionDebug", "User ID: " + currentUserId);

        mDatabase.child("demandes_adoption")
                .orderByChild("annonceUserId")
                .equalTo(currentUserId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        demandeList.clear();
                        Log.d("AdoptionDebug", "Nombre de demandes trouvées: " + dataSnapshot.getChildrenCount());

                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            try {
                                DemandeAdoption demande = snapshot.getValue(DemandeAdoption.class);
                                if (demande != null) {
                                    // Correction pour le champ mal orthographié
                                    if (snapshot.hasChild("nomAnimal")) {
                                        demande.setNomAnimal(snapshot.child("nomAnimal").getValue(String.class));
                                    }

                                    demande.setId(snapshot.getKey());
                                    demandeList.add(demande);
                                    Log.d("AdoptionDebug", "Demande ajoutée: " + demande.getNomAnimal());
                                }
                            } catch (Exception e) {
                                Log.e("AdoptionError", "Erreur parsing: " + e.getMessage());
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Log.e("AdoptionError", "Erreur Firebase: " + databaseError.getMessage());
                    }
                });
    }
    private void loadUserName(DemandeAdoption demande, String demandeId) {
        mDatabase.child("users").child(demande.getDemandeurId()).child("name")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        String userName = dataSnapshot.getValue(String.class);
                        if (userName != null) {

                            // Mettez à jour la demande dans la liste
                            int index = -1;
                            for (int i = 0; i < demandeList.size(); i++) {
                                if (demandeList.get(i).getId().equals(demandeId)) {
                                    index = i;
                                    break;
                                }
                            }
                            if (index != -1) {
                                adapter.notifyItemChanged(index);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Log.e("AdoptionDemandes", "Erreur de chargement du nom utilisateur");
                    }
                });
    }
}