package com.example.animo;

public class DemandeAdoption {
    private String id;
    private String annonceId;
    private String annonceUserId;
    private String demandeurId;
    private String demandeurNom;
    private String nomAnimal;
    private String imageAnimal;
    private String statut;
    private long timestamp;
    private String demandeurName;
    public DemandeAdoption() {
        // Constructeur vide requis pour Firebase
    }

    public DemandeAdoption(String id, String annonceId, String annonceUserId, String demandeurId,
                           String demandeurName, String nomAnimal, String imageAnimal, String statut) {
        this.id = id;
        this.annonceId = annonceId;
        this.annonceUserId = annonceUserId;
        this.demandeurId = demandeurId;
        this.demandeurName = demandeurName;
        this.nomAnimal = nomAnimal;
        this.imageAnimal = imageAnimal;
        this.statut = statut;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters et setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAnnonceId() { return annonceId; }
    public void setAnnonceId(String annonceId) { this.annonceId = annonceId; }
    public String getAnnonceUserId() { return annonceUserId; }
    public void setAnnonceUserId(String annonceUserId) { this.annonceUserId = annonceUserId; }
    public String getDemandeurId() { return demandeurId; }
    public void setDemandeurId(String demandeurId) { this.demandeurId = demandeurId; }
    public String getDemandeurName() { return demandeurName; }
    public void setDemandeurName(String demandeurName) { this.demandeurName = demandeurName; }
    public String getNomAnimal() { return nomAnimal; }
    public void setNomAnimal(String nomAnimal) { this.nomAnimal = nomAnimal; }
    public String getImageAnimal() { return imageAnimal; }
    public void setImageAnimal(String imageAnimal) { this.imageAnimal = imageAnimal; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}