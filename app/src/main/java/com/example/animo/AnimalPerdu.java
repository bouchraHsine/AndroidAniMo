package com.example.animo;

public class AnimalPerdu {
    private String id;
    private String nom;
    private String espece;  // Note: différent de "especc" dans Firebase
    private String ville;
    private String telephone;
    private String description;
    private String dateDisparition;
    private String imageUrl;
    private String genre;
    private long timestamp;
    // Constructeur vide requis pour Firebase
    public AnimalPerdu() {}

    // Getters et setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getEspece() { return espece; }
    public void setEspece(String espece) { this.espece = espece; }

    public String getDateDisparition() { return dateDisparition; }
    public void setDateDisparition(String dateDisparition) { this.dateDisparition = dateDisparition; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}