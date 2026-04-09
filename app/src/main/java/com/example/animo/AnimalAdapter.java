package com.example.animo;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.List;
import java.util.Map;

public class AnimalAdapter extends RecyclerView.Adapter<AnimalAdapter.AnimalViewHolder> {

    private Context context;
    private List<Animal> animalList;
    private DatabaseReference favoritesRef;
    private String userId;
    private String currentUserId;

    public AnimalAdapter(Context context, List<Animal> animalList) {
        this.context = context;
        this.animalList = animalList;

        // Initialisation Firebase
        FirebaseAuth auth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = auth.getCurrentUser();
        currentUserId = currentUser != null ? currentUser.getUid() : null;
        userId = currentUserId != null ? currentUserId : "";

        if (userId != null && !userId.isEmpty()) {
            favoritesRef = FirebaseDatabase.getInstance()
                    .getReference("favorites")
                    .child(userId);
        } else {
            favoritesRef = null;
        }
    }

    @NonNull
    @Override
    public AnimalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_animal, parent, false);
        return new AnimalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AnimalViewHolder holder, int position) {
        Animal animal = animalList.get(position);
        Log.d("AnimalAdapter", "Chargement animal: " + animal.getNom() +
                " - URL: " + animal.getImageUrl());

        // Affichage des informations de l'animal
        holder.textViewName.setText(animal.getNom());
        holder.textViewSpecies.setText(animal.getEspece());
        holder.textViewGender.setText("(" + animal.getGenre() + ")");
        holder.textViewBirthDate.setText("Né(e) le: " + animal.getNaissance());
        holder.textViewPublishDate.setText("Publié le: " + animal.getDatePublication());
        holder.textViewDescription.setText(animal.getDescription());

        // Gestion de l'image avec Glide
        if (animal.getImageUrl() != null && !animal.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(animal.getImageUrl())
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.error_image)
                    .into(holder.imageViewAnimal);
        } else {
            holder.imageViewAnimal.setImageResource(R.drawable.placeholder_image);
        }

        // Gestion des incompatibilités
        if (animal.getIncompatibilites() != null && !animal.getIncompatibilites().isEmpty()) {
            StringBuilder incompatibilities = new StringBuilder("Incompatibilités: ");
            boolean hasIncompatibilities = false;

            for (Map.Entry<String, Boolean> entry : animal.getIncompatibilites().entrySet()) {
                if (entry.getValue()) {
                    incompatibilities.append(entry.getKey()).append(", ");
                    hasIncompatibilities = true;
                }
            }

            if (hasIncompatibilities) {
                incompatibilities.setLength(incompatibilities.length() - 2);
                holder.textViewIncompatibilities.setText(incompatibilities.toString());
            } else {
                holder.textViewIncompatibilities.setText("Aucune incompatibilité");
            }
        } else {
            holder.textViewIncompatibilities.setText("Aucune incompatibilité");
        }

        // Masquer les boutons si l'utilisateur est le propriétaire
        if (currentUserId != null && currentUserId.equals(animal.getUserId())) {
            holder.buttonRequest.setVisibility(View.GONE);
            holder.buttonMessage.setVisibility(View.GONE);
        } else {
            holder.buttonRequest.setVisibility(View.VISIBLE);
            holder.buttonMessage.setVisibility(View.VISIBLE);
        }

        // Gestion du bouton de demande d'adoption
        holder.buttonRequest.setOnClickListener(v -> {
            sendAdoptionRequest(animal);
        });

        // Gestion du bouton de message
        holder.buttonMessage.setOnClickListener(v -> {
            openMessageDialog(animal);
        });

        // Vérification des favoris
        checkFavoriteStatus(animal.getId(), holder.imageViewFavorite);

        // Gestion du clic sur le cœur des favoris
        holder.imageViewFavorite.setOnClickListener(v -> {
            toggleFavorite(animal.getId(), holder.imageViewFavorite);
        });
    }

    @Override
    public int getItemCount() {
        return animalList.size();
    }

    private void sendAdoptionRequest(Animal animal) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(context, "Connectez-vous pour envoyer une demande", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference formRef = FirebaseDatabase.getInstance().getReference()
                .child("formulaires").child(currentUser.getUid());

        formRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    createAdoptionRequest(animal);
                    Toast.makeText(context, "Demande envoyée pour " + animal.getNom(), Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent = new Intent(context, FormulaireActivity.class);
                    intent.putExtra("annonce_id", animal.getId());
                    context.startActivity(intent);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(context, "Erreur: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createAdoptionRequest(Animal animal) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        DatabaseReference demandesRef = FirebaseDatabase.getInstance()
                .getReference("demandes_adoption").push();

        DemandeAdoption demande = new DemandeAdoption(
                demandesRef.getKey(),
                animal.getId(),
                animal.getUserId(),
                currentUser.getUid(),
                currentUser.getDisplayName(),
                animal.getNom(),
                animal.getImageUrl(),
                "en cours"
        );

        demandesRef.setValue(demande)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(context, "Demande envoyée avec succès!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Erreur lors de l'envoi de la demande", Toast.LENGTH_SHORT).show();
                });
    }

    private void openMessageDialog(Animal animal) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(context, "Veuillez vous connecter", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUser.getUid().equals(animal.getUserId())) {
            Toast.makeText(context, "Vous ne pouvez pas vous envoyer de message", Toast.LENGTH_SHORT).show();
            return;
        }

        // Créer un ID de conversation unique
        String conversationId = generateConversationId(currentUser.getUid(), animal.getUserId());

        Intent intent = new Intent(context, ChatActivity.class);
        intent.putExtra("conversationId", conversationId);
        intent.putExtra("otherUserId", animal.getUserId());
        intent.putExtra("otherUserName", animal.getNom()); // Utilisez le nom de l'animal comme fallback
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        // Ajout de logs pour le débogage
        Log.d("AnimalAdapter", "Lancement de ChatActivity avec:");
        Log.d("AnimalAdapter", "conversationId: " + conversationId);
        Log.d("AnimalAdapter", "otherUserId: " + animal.getUserId());

        context.startActivity(intent);
    }

    private String generateConversationId(String userId1, String userId2) {
        return userId1.compareTo(userId2) < 0 ?
                userId1 + "_" + userId2 :
                userId2 + "_" + userId1;
    }
    private void checkFavoriteStatus(String animalId, ImageView imageView) {
        if (favoritesRef == null) return;

        favoritesRef.child(animalId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    imageView.setImageResource(R.drawable.ic_favorite_red);
                    imageView.setTag("favorited");
                } else {
                    imageView.setImageResource(R.drawable.ic_favorite_border);
                    imageView.setTag("not_favorited");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(context, "Erreur: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void toggleFavorite(String animalId, ImageView imageView) {
        if (userId.isEmpty()) {
            Toast.makeText(context, "Connectez-vous pour ajouter aux favoris", Toast.LENGTH_SHORT).show();
            return;
        }

        String tag = (String) imageView.getTag();
        if (tag != null && tag.equals("favorited")) {
            favoritesRef.child(animalId).removeValue()
                    .addOnSuccessListener(aVoid -> {
                        imageView.setImageResource(R.drawable.ic_favorite_border);
                        imageView.setTag("not_favorited");
                        Toast.makeText(context, "Retiré des favoris", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(context, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        } else {
            favoritesRef.child(animalId).setValue(true)
                    .addOnSuccessListener(aVoid -> {
                        imageView.setImageResource(R.drawable.ic_favorite_red);
                        imageView.setTag("favorited");
                        Toast.makeText(context, "Ajouté aux favoris", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(context, "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    public static class AnimalViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewAnimal, imageViewFavorite;
        TextView textViewName, textViewSpecies, textViewGender;
        TextView textViewBirthDate, textViewPublishDate, textViewDescription, textViewIncompatibilities;
        Button buttonRequest, buttonMessage;

        public AnimalViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewAnimal = itemView.findViewById(R.id.imageViewAnimal);
            imageViewFavorite = itemView.findViewById(R.id.imageViewFavorite);
            textViewName = itemView.findViewById(R.id.textViewName);
            textViewSpecies = itemView.findViewById(R.id.textViewSpecies);
            textViewGender = itemView.findViewById(R.id.textViewGender);
            textViewBirthDate = itemView.findViewById(R.id.textViewBirthDate);
            textViewPublishDate = itemView.findViewById(R.id.textViewPublishDate);
            textViewDescription = itemView.findViewById(R.id.textViewDescription);
            textViewIncompatibilities = itemView.findViewById(R.id.textViewIncompatibilities);
            buttonRequest = itemView.findViewById(R.id.buttonRequest);
            buttonMessage = itemView.findViewById(R.id.buttonMessage);
        }
    }
}