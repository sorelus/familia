package com.familytree.service;

import com.familytree.model.*;
import com.familytree.repository.PersonRepository;
import com.familytree.repository.MarriageRepository;
import com.familytree.repository.FamilyLinkRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GraphServiceTest {

    @Mock
    private PersonRepository personRepository;

    @Mock
    private MarriageRepository marriageRepository;

    @Mock
    private FamilyLinkRepository familyLinkRepository;

    @InjectMocks
    private GraphService graphService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetNodeWithRelations_ExistingPerson() {
        // Given
        Long personId = 1L;
        Person mockPerson = new Person("Jean", "Dupont", LocalDate.of(1980, 1, 1), Gender.HOMME, "Paris");
        mockPerson.setId(personId);

        when(personRepository.findById(personId)).thenReturn(Optional.of(mockPerson));

        // When
        Person result = graphService.getPersonWithRelations(personId);

        // Then
        assertNotNull(result);
        assertEquals(personId, result.getId());
    }

    @Test
    void testGetNodeWithRelations_NonExistingPerson() {
        // Given
        Long personId = 999L;
        when(personRepository.findById(personId)).thenReturn(Optional.empty());

        // When
        Person result = graphService.getPersonWithRelations(personId);

        // Then
        assertNull(result);
    }

    @Test
    void testGetChildren() {
        // Given
        Long motherId = 1L;
        Person child1 = new Person("Pierre", "Dupont", LocalDate.of(2005, 6, 15), Gender.HOMME, "Paris");
        Person child2 = new Person("Sophie", "Dupont", LocalDate.of(2008, 3, 22), Gender.FEMME, "Paris");

        FamilyLink link1 = new FamilyLink();
        link1.setMother(new Person("", "", null, Gender.HOMME, null));
        link1.setChild(child1);
        
        FamilyLink link2 = new FamilyLink();
        link2.setMother(new Person("", "", null, Gender.HOMME, null));
        link2.setChild(child2);

        when(familyLinkRepository.findAllByMother_Id(motherId)).thenReturn(Arrays.asList(link1, link2));

        // When
        List<Person> children = graphService.getChildrenOfPerson(motherId);

        // Then
        assertEquals(2, children.size());
    }

    @Test
    void testGetMarriages() {
        // Given
        Long personId = 1L;
        Marriage marriage1 = new Marriage();
        Marriage marriage2 = new Marriage();

        when(marriageRepository.findAllByPerson_id(personId)).thenReturn(Arrays.asList(marriage1, marriage2));

        // When
        List<Marriage> marriages = graphService.getMarriagesOfPerson(personId);

        // Then
        assertEquals(2, marriages.size());
    }
}