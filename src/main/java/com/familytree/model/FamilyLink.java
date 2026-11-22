package com.familytree.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "family_links")
public class FamilyLink {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "mother_id")
    private Person mother; // FEMME
    
    // Suppression de l'attribut marriage pour respecter la règle métier :
    // "un enfant est rattaché uniquement à sa mère, pas à un couple spécifique"

    @ManyToOne
    @JoinColumn(name = "child_id")
    private Person child;
    
    // Constructors
    public FamilyLink() {}
    
    // Lien direct avec la mère uniquement - le mariage est géré via la relation Person->Marriage
    public FamilyLink(Person mother, Person child) {
        this.mother = mother;
        this.child = child;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Person getMother() {
        return mother;
    }
    
    public void setMother(Person mother) {
        this.mother = mother;
    }
    
    public Person getChild() {
        return child;
    }
    
    public void setChild(Person child) {
        this.child = child;
    }
}