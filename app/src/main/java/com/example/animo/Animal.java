package com.example.animo;

import java.util.HashMap;
import java.util.Map;

public class Animal {
    private String id;
    private String nom;
    private String espece;
    private String genre;
    private String naissance;
    private String description;
    private String imageUrl;
    private Map<String, Boolean> incompatibilites;
    private String datePublication;
    private String userId;

    private String userDisplayName;
    // Constructeur vide nécessaire pour Firebase
    public Animal() {
    }

    public Animal(String id, String nom, String espece, String genre, String naissance,
                  String description, String imageUrl, Map<String, Boolean> incompatibilites,
                  String datePublication , String userId, String userDisplayName) {
        this.id = id;
        this.nom = nom;
        this.espece = espece;
        this.genre = genre;
        this.naissance = naissance;
        this.description = description;
        this.imageUrl = imageUrl;
        this.incompatibilites = incompatibilites;
        this.datePublication = datePublication;
        this.userId = userId;
        this.userDisplayName = userDisplayName;
    }

    // Getters et setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
    public String getUserId() {
        return userId;
    }
    public String getUserDisplayName() {
        return userDisplayName;
    }

    public void setUserDisplayName(String userDisplayName) {
        this.userDisplayName = userDisplayName;
    }

    // Ajoutez le setter
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEspece() {
        return espece;
    }

    public void setEspece(String espece) {
        this.espece = espece;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getNaissance() {
        return naissance;
    }

    public void setNaissance(String naissance) {
        this.naissance = naissance;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Map<String, Boolean> getIncompatibilites() {
        return incompatibilites;
    }

    public void setIncompatibilites(Map<String, Boolean> incompatibilites) {
        this.incompatibilites = incompatibilites;
    }

    public String getDatePublication() {
        return datePublication;
    }

    public void setDatePublication(String datePublication) {
        this.datePublication = datePublication;
    }



}