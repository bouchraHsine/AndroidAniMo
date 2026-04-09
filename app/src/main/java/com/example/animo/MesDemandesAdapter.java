package com.example.animo;

import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class MesDemandesAdapter extends RecyclerView.Adapter<MesDemandesAdapter.DemandeViewHolder> {

    private Context context;
    private List<DemandeAdoption> demandeList;
    private DatabaseReference mDatabase;

    public MesDemandesAdapter(Context context, List<DemandeAdoption> demandeList) {
        this.context = context;
        this.demandeList = demandeList;
        this.mDatabase = FirebaseDatabase.getInstance().getReference();
    }

    @NonNull
    @Override
    public DemandeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_mes_demandes, parent, false);
        return new DemandeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DemandeViewHolder holder, int position) {
        DemandeAdoption demande = demandeList.get(position);

        // Afficher les données de la demande
        holder.textNomAnimal.setText(demande.getNomAnimal() != null ? demande.getNomAnimal() : "Nom non disponible");
        holder.textStatut.setText("Statut: " + demande.getStatut());

        // Charger l'image de l'animal
        Glide.with(context)
                .load(demande.getImageAnimal())
                .placeholder(R.drawable.placeholder_image)
                .into(holder.imageAnimal);

        // Gestion du clic sur l'icône de suppression
        holder.iconDelete.setOnClickListener(v -> {
            showDeleteConfirmationDialog(demande.getId(), position);
        });
    }

    private void showDeleteConfirmationDialog(String demandeId, int position) {
        new AlertDialog.Builder(context)
                .setTitle("Confirmation de suppression")
                .setMessage("Êtes-vous sûr de vouloir supprimer cette demande ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    // Vérifier que l'utilisateur a le droit de supprimer
                    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                    if (currentUser != null &&
                            (demandeList.get(position).getDemandeurId().equals(currentUser.getUid()) ||
                                    demandeList.get(position).getAnnonceUserId().equals(currentUser.getUid()))) {

                        deleteDemande(demandeId, position);
                    } else {
                        Toast.makeText(context, "Vous n'avez pas la permission de supprimer cette demande", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }
    private void deleteDemande(String demandeId, int position) {
        Log.d("FirebaseDelete", "Tentative de suppression de: " + demandeId);

        mDatabase.child("demandes_adoption").child(demandeId)
                .removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FirebaseDelete", "Suppression réussie");
                        // Mise à jour de la liste locale
                        demandeList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, demandeList.size());
                        Toast.makeText(context, "Demande supprimée avec succès", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.e("FirebaseDelete", "Erreur de suppression", task.getException());
                        Toast.makeText(context, "Échec de la suppression: " +
                                        (task.getException() != null ? task.getException().getMessage() : ""),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public int getItemCount() {
        return demandeList.size();
    }

    public static class DemandeViewHolder extends RecyclerView.ViewHolder {
        ImageView imageAnimal, iconDelete;
        TextView textNomAnimal, textStatut;

        public DemandeViewHolder(@NonNull View itemView) {
            super(itemView);
            imageAnimal = itemView.findViewById(R.id.imageAnimal);
            textNomAnimal = itemView.findViewById(R.id.textNomAnimal);
            textStatut = itemView.findViewById(R.id.textStatut);
            iconDelete = itemView.findViewById(R.id.iconDelete);
        }
    }
}