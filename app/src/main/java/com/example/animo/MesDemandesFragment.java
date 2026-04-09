package com.example.animo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class MesDemandesFragment extends Fragment {

    private RecyclerView recyclerView;
    private MesDemandesAdapter adapter;
    private List<DemandeAdoption> demandeList;
    private DatabaseReference mDatabase;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mes_demandes, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewMesDemandes);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        demandeList = new ArrayList<>();
        adapter = new MesDemandesAdapter(getContext(), demandeList);
        recyclerView.setAdapter(adapter);

        mDatabase = FirebaseDatabase.getInstance().getReference();
        loadMesDemandes();

        return view;
    }

    private void loadMesDemandes() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        mDatabase.child("demandes_adoption").orderByChild("demandeurId").equalTo(currentUserId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        demandeList.clear();
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            DemandeAdoption demande = snapshot.getValue(DemandeAdoption.class);
                            if (demande != null) {
                                demandeList.add(demande);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Toast.makeText(getContext(), "Erreur de chargement des demandes", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}