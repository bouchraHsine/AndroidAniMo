package com.example.animo;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.animo.R;
import com.example.animo.Annonce;

import java.util.List;

public class AnnonceAdapter extends RecyclerView.Adapter<AnnonceAdapter.AnnonceViewHolder> {

    private List<Annonce> annonces;
    private OnAnnonceClickListener listener;

    public AnnonceAdapter(List<Annonce> annonces, OnAnnonceClickListener listener) {
        this.annonces = annonces;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AnnonceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_annonce, parent, false);
        return new AnnonceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AnnonceViewHolder holder, int position) {
        Annonce annonce = annonces.get(position);

        // Charger l'image
        Glide.with(holder.itemView.getContext())
                .load(annonce.getImageUrl())
                .placeholder(R.drawable.placeholder_image)
                .into(holder.imageView);

        holder.nomTextView.setText(annonce.getNom());
        holder.especeTextView.setText(annonce.getEspece());
        holder.dateTextView.setText("Publié le " + annonce.getDatePublication());

        holder.btnModifier.setOnClickListener(v -> {
            if (listener != null) {
                listener.onModifyClick(annonce);
            }
        });

        holder.btnSupprimer.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(annonce);
            }
        });
    }

    @Override
    public int getItemCount() {
        return annonces.size();
    }

    public interface OnAnnonceClickListener {
        void onModifyClick(Annonce annonce);
        void onDeleteClick(Annonce annonce);
    }

    static class AnnonceViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView nomTextView, especeTextView, dateTextView;
        Button btnModifier, btnSupprimer;

        public AnnonceViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.image_annonce);
            nomTextView = itemView.findViewById(R.id.nom_annonce);
            especeTextView = itemView.findViewById(R.id.espece_annonce);
            dateTextView = itemView.findViewById(R.id.date_annonce);
            btnModifier = itemView.findViewById(R.id.btn_modifier);
            btnSupprimer = itemView.findViewById(R.id.btn_supprimer);
        }
    }
}