package com.familytree.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "persons")
public class Person {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String city;  // Ville de résidence
    
    @Enumerated(EnumType.STRING)
    private Gender gender;
    
    // Métadonnées pour le cycle de vie des mots de passe
    @Column(name = "must_change_password")
    private Boolean mustChangePassword = false;
    
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime createdAt;
    
    @Temporal(TemporalType.TIMESTAMP)
    private LocalDateTime updatedAt;
    
    // Modifié pour utiliser FamilyLink au lieu de List<FamilyLink> directement
    @OneToMany(mappedBy = "mother", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FamilyLink> familyLinks;  // C'est le bon champ pour les liens familiaux

    // Pour simplifier la logique métier dans GraphService, je conserve l'ancien champ mais j'ajoute un getter spécifique
    @Transient
    private List<FamilyLink> children;
    
    @OneToMany(mappedBy = "person", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Marriage> marriages;
    
    // Constructors
    public Person() {}
    
    public Person(String firstName, String lastName, LocalDate birthDate, Gender gender, String city) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.city = city;
        this.gender = gender;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public LocalDate getBirthDate() {
        return birthDate;
    }
    
    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public Gender getGender() {
        return gender;
    }
    
    public void setGender(Gender gender) {
        this.gender = gender;
    }

    // Getters et Setteurs pour les métadonnées
    public Boolean getMustChangePassword() {
        return mustChangePassword;
    }

    public void setMustChangePassword(Boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Accesseur pour les liens familiaux (utilisé par le service)
    public List<FamilyLink> getFamilyLinks() {
        return familyLinks;
    }
    
    public void setFamilyLinks(List<FamilyLink> familyLinks) {
        this.familyLinks = familyLinks;
    }
    
    // Accesseur spécifique pour enfants (pour compatibilité avec GraphService)
    public List<FamilyLink> getChildren() {
        return children;
    }
    
    public void setChildren(List<FamilyLink> children) {
        this.children = children;
    }

    public List<Marriage> getMarriages() {
        return marriages;
    }

    public void setMarriages(List<Marriage> marriages) {
        this.marriages = marriages;
    }

    // Utility method to get full name
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Méthode pour convertir en DTO
    public com.familytree.dto.PersonDTO toDTO() {
        return new com.familytree.dto.PersonDTO(
            this.id,
            this.firstName,
            this.lastName,
            this.birthDate,
            this.city,
            this.gender != null ? this.gender.name() : "HOMME",
            this.mustChangePassword
        );
    }
}
