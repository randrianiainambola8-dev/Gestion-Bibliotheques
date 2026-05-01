package com.bibliotheques.gestion_bibliotheques.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name="etudiant")

public class Etudiant {
    
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long idEtudiant;
    
    @Column(nullable=false)
    @NotBlank(message = "Le nom est obligatoire")
    @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]+$", message = "Seulement des lettres")
    private String nomEtudiant;
    
    @Pattern(regexp = "^[A-Za-zÀ-ÿ\\s]*$", message = "Seulement des lettres")
    private String prenomEtudiant;
    
    
    @Column(nullable=false , unique=true)
    @NotBlank(message = "Email obligatoire")
    @Email(message = "Email invalide")
    private String email;
    
    @Column(nullable=false)
    @NotBlank(message = "Filière obligatoire")
    private String filiere;
    
    @Column(nullable=false)
    @NotBlank(message = "Niveau obligatoire")
    private String niveau;
    
    @Column(nullable=false)
    @NotBlank(message = "Établissement obligatoire")
    private String etablissement;
    
    @Column(nullable=false)
    @NotBlank(message = "Adresse obligatoire")
    private String adresse;
    
    @Column(nullable=false)
    @NotBlank(message = "Téléphone obligatoire")
    @Pattern(regexp = "^[0-9]+$", message = "Seulement des chiffres")
    private String telephone;
    
    @Column(nullable=false)
    
    private boolean actif=true;

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public Long getIdEtudiant() {
        return idEtudiant;
    }
    
    @Column
    private String photo; // nom du fichier image
    
    
    public void setIdEtudiant(Long idEtudiant) {
        this.idEtudiant = idEtudiant;
    }

    public String getNomEtudiant() {
        return nomEtudiant;
    }

    public void setNomEtudiant(String nomEtudiant) {
        this.nomEtudiant = nomEtudiant;
    }

    public String getPrenomEtudiant() {
        return prenomEtudiant;
    }

    public void setPrenomEtudiant(String prenomEtudiant) {
        this.prenomEtudiant = prenomEtudiant;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        this.filiere = filiere;
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }

    public String getEtablissement() {
        return etablissement;
    }

    public void setEtablissement(String etablissement) {
        this.etablissement = etablissement;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
     
    //photo
    public String getPhoto() { return photo; }
    public void setPhoto(String photo) { this.photo = photo; }
}
