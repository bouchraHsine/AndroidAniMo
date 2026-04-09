package com.example.animo;

import java.util.HashMap;
import java.util.Map;

public class Annonce {
    private String id;
    private String nom;
    private String espece;
    private String naissance;
    private String genre;
    private String description;
    private Map<String, Boolean> incompatibilities;
    private String imageUrl;
    private String userId;
    private String datePublication;

    // Constructeur vide requis pour Firebase
    public Annonce() {}

    // Getters et Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEspece() { return espece; }
    public void setEspece(String espece) { this.espece = espece; }

    public String getNaissance() { return naissance; }
    public void setNaissance(String naissance) { this.naissance = naissance; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Map<String, Boolean> getIncompatibilities() { return incompatibilities; }
    public void setIncompatibilities(Map<String, Boolean> incompatibilities) {
        this.incompatibilities = incompatibilities;
    }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDatePublication() { return datePublication; }
    public void setDatePublication(String datePublication) { this.datePublication = datePublication; }
}