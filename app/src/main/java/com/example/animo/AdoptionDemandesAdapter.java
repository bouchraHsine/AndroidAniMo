package com.example.animo;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class AdoptionDemandesAdapter extends RecyclerView.Adapter<AdoptionDemandesAdapter.DemandeViewHolder> {

    private Context context;
    private List<DemandeAdoption> demandeList;
    private DatabaseReference mDatabase;

    public AdoptionDemandesAdapter(Context context, List<DemandeAdoption> demandeList) {
        this.context = context;
        this.demandeList = demandeList;
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
    }

    @NonNull
    @Override
    public DemandeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_demande_adoption, parent, false);
        return new DemandeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DemandeViewHolder holder, int position) {
        DemandeAdoption demande = demandeList.get(position);

        holder.textNomAnimal.setText(demande.getNomAnimal());

        holder.textStatut.setText("Statut: " + demande.getStatut());
        // Dans onBindViewHolder, retirez les références à demandeurName
        holder.iconMessage.setOnClickListener(v -> {
            openChatWithUser(demande.getDemandeurId(), ""); // Passer une chaîne vide
        });
        Glide.with(context)
                .load(demande.getImageAnimal())
                .placeholder(R.drawable.placeholder_image)
                .into(holder.imageAnimal);
        holder.iconView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DemandeDetailActivity.class);
            intent.putExtra("demandeur_id", demande.getDemandeurId());
            context.startActivity(intent);
        });


        if (!demande.getStatut().equals("en cours")) {
            holder.btnAccepter.setVisibility(View.GONE);
            holder.btnRefuser.setVisibility(View.GONE);
        } else {
            holder.btnAccepter.setVisibility(View.VISIBLE);
            holder.btnRefuser.setVisibility(View.VISIBLE);

            holder.btnAccepter.setOnClickListener(v -> {
                updateDemandeStatus(demande.getId(), "accepté", position);
            });

            holder.btnRefuser.setOnClickListener(v -> {
                updateDemandeStatus(demande.getId(), "refusé", position);
            });
        }
    }

    private void updateDemandeStatus(String demandeId, String newStatus, int position) {
        mDatabase.child("demandes_adoption").child(demandeId).child("statut")
                .setValue(newStatus)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        demandeList.get(position).setStatut(newStatus);
                        notifyItemChanged(position);
                        Toast.makeText(context, "Demande " + newStatus, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Erreur lors de la mise à jour", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void openChatWithUser(String otherUserId, String otherUserName) {
        // Vérifier si l'utilisateur est connecté
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(context, "Vous devez être connecté", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentUserId = currentUser.getUid();

        // Générer un ID de conversation unique basé sur les IDs des utilisateurs
        String conversationId = generateConversationId(currentUserId, otherUserId);

        // Ouvrir l'activité de chat
        Intent intent = new Intent(context, ChatActivity.class);
        intent.putExtra("conversationId", conversationId);
        intent.putExtra("otherUserId", otherUserId);
        intent.putExtra("otherUserName", otherUserName);
        context.startActivity(intent);
    }

    private String generateConversationId(String userId1, String userId2) {
        // Créer un ID de conversation unique et cohérent peu importe l'ordre des IDs
        return userId1.compareTo(userId2) < 0
                ? userId1 + "_" + userId2
                : userId2 + "_" + userId1;
    }
    @Override
    public int getItemCount() {
        return demandeList.size();
    }

    public static class DemandeViewHolder extends RecyclerView.ViewHolder {
        ImageView imageAnimal ,iconView , iconMessage;
        TextView textNomAnimal, textDemandeur, textStatut;
        Button btnAccepter, btnRefuser;

        public DemandeViewHolder(@NonNull View itemView) {
            super(itemView);
            imageAnimal = itemView.findViewById(R.id.imageAnimal);
            textNomAnimal = itemView.findViewById(R.id.textNomAnimal);
            textStatut = itemView.findViewById(R.id.textStatut);
            iconView = itemView.findViewById(R.id.iconView);
            btnAccepter = itemView.findViewById(R.id.btnAccepter);
            btnRefuser = itemView.findViewById(R.id.btnRefuser);
            iconMessage = itemView.findViewById(R.id.iconMessage);

        }
    }
}