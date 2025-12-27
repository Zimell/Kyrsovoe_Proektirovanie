package ru.demo.demo2.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class VolunteerTest {

    @Test
    void shouldCreateVolunteerWithAllFields() {
        String fio = "Тестов Тест Тестович";
        LocalDate birthDate = LocalDate.of(2000, 1, 1);
        String phone = "+7-900-000-0000";
        String email = "test@test.ru";
        
        Volunteer volunteer = new Volunteer(fio, birthDate, phone, email);
        
        assertEquals(fio, volunteer.getFio());
        assertEquals(birthDate, volunteer.getBirthDate());
        assertEquals(phone, volunteer.getPhone());
        assertEquals(email, volunteer.getEmail());
        assertNotNull(volunteer.getRegisteredAt());
    }

    @Test
    void shouldSetRegisteredAtToCurrentDate() {
        Volunteer volunteer = new Volunteer();
        assertNotNull(volunteer.getRegisteredAt());
        assertEquals(LocalDate.now(), volunteer.getRegisteredAt());
    }

    @Test
    void shouldHaveParticipationsList() {
        Volunteer volunteer = new Volunteer();
        assertNotNull(volunteer.getParticipations());
        assertTrue(volunteer.getParticipations().isEmpty());
    }

    @Test
    void shouldSetAndGetAllProperties() {
        Volunteer volunteer = new Volunteer();
        
        volunteer.setId(1);
        volunteer.setFio("Test");
        volunteer.setBirthDate(LocalDate.of(1995, 5, 15));
        volunteer.setPhone("+7-900-111-1111");
        volunteer.setEmail("test@mail.ru");
        volunteer.setRegisteredAt(LocalDate.of(2025, 1, 1));
        
        assertEquals(1, volunteer.getId());
        assertEquals("Test", volunteer.getFio());
        assertEquals(LocalDate.of(1995, 5, 15), volunteer.getBirthDate());
        assertEquals("+7-900-111-1111", volunteer.getPhone());
        assertEquals("test@mail.ru", volunteer.getEmail());
        assertEquals(LocalDate.of(2025, 1, 1), volunteer.getRegisteredAt());
    }

    @Test
    void shouldReturnFioInToString() {
        Volunteer volunteer = new Volunteer();
        volunteer.setFio("Иванов Иван");
        
        assertEquals("Иванов Иван", volunteer.toString());
    }
}
