package com.example.animo;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.util.List;

public class AnimalPerduAdapter extends RecyclerView.Adapter<AnimalPerduAdapter.AnimalPerduViewHolder> {

    private final Context context;
    private final List<AnimalPerdu> animauxList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(AnimalPerdu animal);
    }

    public AnimalPerduAdapter(Context context, List<AnimalPerdu> animauxList) {
        this.context = context;
        this.animauxList = animauxList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public AnimalPerduViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.activity_detail_animal_perdu, parent, false);
        return new AnimalPerduViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AnimalPerduViewHolder holder, int position) {
        AnimalPerdu animal = animauxList.get(position);

        // Chargement de l'image
        if (animal.getImageUrl() != null && !animal.getImageUrl().isEmpty()) {
            Glide.with(context)
                    .load(animal.getImageUrl())
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.drawable.placeholder_image)
                    .error(R.drawable.placeholder_error)
                    .into(holder.imageView);
        }

        // Affichage des informations
        holder.textNom.setText(animal.getNom() != null ? animal.getNom() : "Non renseigné");
        holder.textEspece.setText(String.format("%s • %s",
                animal.getEspece() != null ? animal.getEspece() : "",
                animal.getGenre() != null ? animal.getGenre() : ""));
        holder.textVille.setText(animal.getVille() != null ? animal.getVille() : "");
        holder.textDate.setText(animal.getDateDisparition() != null ?
                "Perdu le " + animal.getDateDisparition() : "");
        holder.textDescription.setText(animal.getDescription() != null ?
                animal.getDescription() : "");
        holder.textContact.setText(animal.getTelephone() != null ?
                "Contact: " + animal.getTelephone() : "");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(animal);
            }
        });
    }

    @Override
    public int getItemCount() {
        return animauxList.size();
    }

    public static class AnimalPerduViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView textNom, textEspece, textVille, textDate, textDescription, textContact;

        public AnimalPerduViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageViewDetail);
            textNom = itemView.findViewById(R.id.textViewNomDetail);
            textEspece = itemView.findViewById(R.id.textViewEspeceDetail);
            textVille = itemView.findViewById(R.id.textViewVilleDetail);
            textDate = itemView.findViewById(R.id.textViewDateDetail);
            textDescription = itemView.findViewById(R.id.textViewDescriptionDetail);
            textContact = itemView.findViewById(R.id.textViewContactDetail);
        }
    }
}