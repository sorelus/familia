package com.familytree.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "marriages")
public class Marriage {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "person_id")
    private Person person; // HOMME
    
    @ManyToOne
    @JoinColumn(name = "spouse_id")
    private Person spouse; // FEMME
    
    private LocalDate marriageDate;

    // Cette relation est gérée via FamilyLink qui fait référence directement à la mère
    // Donc, pas besoin de cette collection ici
    // @OneToMany(mappedBy = "marriage", cascade = CascadeType.ALL, orphanRemoval = true)
    // private List<FamilyLink> familyLinks;

    // Constructors
    public Marriage() {}

    public Marriage(Person person, Person spouse, LocalDate marriageDate) {
        this.person = person;
        this.spouse = spouse;
        this.marriageDate = marriageDate;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Person getPerson() {
        return person;
    }

    public void setPerson(Person person) {
        this.person = person;
    }

    public Person getSpouse() {
        return spouse;
    }

    public void setSpouse(Person spouse) {
        this.spouse = spouse;
    }

    public LocalDate getMarriageDate() {
        return marriageDate;
    }

    public void setMarriageDate(LocalDate marriageDate) {
        this.marriageDate = marriageDate;
    }

    // Supprimé cette propriété car elle n'est pas utilisée
}
