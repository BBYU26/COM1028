package com.flickfinder.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PersonTest {
    private Person person;
    private final int DEFAULT_ID = 1;
    private final String DEFAULT_NAME = "Test Name";
    private final int DEFAULT_BIRTH = 2000;

    @BeforeEach
    public void setUp() {
        person = new Person(DEFAULT_ID, DEFAULT_NAME, DEFAULT_BIRTH);
    }

    @Test
    public void testPersonCreationAndGetters() {
        assertEquals(DEFAULT_ID, person.getId());
        assertEquals(DEFAULT_NAME, person.getName());
        assertEquals(DEFAULT_BIRTH, person.getBirth());
    }

    @Test
    public void testPersonSetters() {
        int newID = 10;
        String newName = "Second Name";
        int newBirth = 1994;

        person.setId(newID);
        person.setName(newName);
        person.setBirth(newBirth);

        assertEquals(newID, person.getId());
        assertEquals(newName, person.getName());
        assertEquals(newBirth, person.getBirth());
    }
}
