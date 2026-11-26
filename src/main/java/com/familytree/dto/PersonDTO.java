package com.familytree.dto;

import java.time.LocalDate;

/**
 * DTO pour la transmission des données de personne via AJAX
 */
public class PersonDTO {
    
    private Long id;
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String city;  // Ville de résidence
    private String gender; // "HOMME" ou "FEMME"
    private Boolean mustChangePassword;
    
    // Relations
    private PersonDTO spouse;      // Conjoint (si applicable)
    private java.util.List<PersonDTO> children;  // Enfants
    
    // Constructors
    public PersonDTO() {}

    public PersonDTO(Long id, String firstName, String lastName, LocalDate birthDate, 
                     String city, String gender, Boolean mustChangePassword) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.city = city;
        this.gender = gender;
        this.mustChangePassword = mustChangePassword;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public Boolean getMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(Boolean mustChangePassword) { 
        this.mustChangePassword = mustChangePassword; 
    }

    public PersonDTO getSpouse() { return spouse; }
    public void setSpouse(PersonDTO spouse) { this.spouse = spouse; }

    public java.util.List<PersonDTO> getChildren() { return children; }
    public void setChildren(java.util.List<PersonDTO> children) { 
        this.children = children; 
    }

    // Utility method to get full name
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
