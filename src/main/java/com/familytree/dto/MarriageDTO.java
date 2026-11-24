package com.familytree.dto;

import java.time.LocalDate;

/**
 * DTO pour la transmission des données de mariage via AJAX
 */
public class MarriageDTO {
    
    private Long id;
    private PersonDTO person;      // HOMME
    private PersonDTO spouse;      // FEMME
    private LocalDate marriageDate;
    
    // Constructors
    public MarriageDTO() {}

    public MarriageDTO(Long id, PersonDTO person, PersonDTO spouse, LocalDate marriageDate) {
        this.id = id;
        this.person = person;
        this.spouse = spouse;
        this.marriageDate = marriageDate;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PersonDTO getPerson() { return person; }
    public void setPerson(PersonDTO person) { this.person = person; }

    public PersonDTO getSpouse() { return spouse; }
    public void setSpouse(PersonDTO spouse) { this.spouse = spouse; }

    public LocalDate getMarriageDate() { return marriageDate; }
    public void setMarriageDate(LocalDate marriageDate) { this.marriageDate = marriageDate; }
}
