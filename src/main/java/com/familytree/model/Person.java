package com.familytree.model;

import jakarta.persistence.*;
import java.time.LocalDate;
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
    private String residence;
    
    @Enumerated(EnumType.STRING)
    private Gender gender;
    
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
    
    public Person(String firstName, String lastName, LocalDate birthDate, String residence, Gender gender) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.residence = residence;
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
    
    public String getResidence() {
        return residence;
    }
    
    public void setResidence(String residence) {
        this.residence = residence;
    }
    
    public Gender getGender() {
        return gender;
    }
    
    public void setGender(Gender gender) {
        this.gender = gender;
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
}
