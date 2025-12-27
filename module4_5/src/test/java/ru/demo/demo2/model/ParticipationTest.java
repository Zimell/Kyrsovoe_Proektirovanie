package ru.demo.demo2.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ParticipationTest {

    @Test
    void shouldCreateParticipationWithVolunteerAndEvent() {
        Volunteer volunteer = new Volunteer();
        volunteer.setFio("Test Volunteer");
        
        Event event = new Event();
        event.setTitle("Test Event");
        
        Participation participation = new Participation(volunteer, event, new BigDecimal("5.0"));
        
        assertEquals(volunteer, participation.getVolunteer());
        assertEquals(event, participation.getEvent());
        assertEquals(new BigDecimal("5.0"), participation.getHoursWorked());
        assertFalse(participation.getConfirmed());
    }

    @Test
    void shouldDefaultToNotConfirmed() {
        Participation participation = new Participation();
        assertFalse(participation.getConfirmed());
    }

    @Test
    void shouldConfirmWithCuratorName() {
        Participation participation = new Participation();
        String curatorName = "Curator Test";
        
        LocalDateTime before = LocalDateTime.now();
        participation.confirm(curatorName);
        LocalDateTime after = LocalDateTime.now();
        
        assertTrue(participation.getConfirmed());
        assertEquals(curatorName, participation.getConfirmedBy());
        assertNotNull(participation.getConfirmedAt());
        assertTrue(participation.getConfirmedAt().isAfter(before.minusSeconds(1)));
        assertTrue(participation.getConfirmedAt().isBefore(after.plusSeconds(1)));
    }

    @Test
    void shouldGetVolunteerFioFromVolunteer() {
        Volunteer volunteer = new Volunteer();
        volunteer.setFio("Петров Петр");
        
        Participation participation = new Participation();
        participation.setVolunteer(volunteer);
        
        assertEquals("Петров Петр", participation.getVolunteerFio());
    }

    @Test
    void shouldGetEventTitleFromEvent() {
        Event event = new Event();
        event.setTitle("Уборка парка");
        
        Participation participation = new Participation();
        participation.setEvent(event);
        
        assertEquals("Уборка парка", participation.getEventTitle());
    }

    @Test
    void shouldReturnEmptyStringWhenVolunteerIsNull() {
        Participation participation = new Participation();
        assertEquals("", participation.getVolunteerFio());
    }

    @Test
    void shouldReturnEmptyStringWhenEventIsNull() {
        Participation participation = new Participation();
        assertEquals("", participation.getEventTitle());
    }

    @Test
    void shouldSetAndGetAllProperties() {
        Participation participation = new Participation();
        
        participation.setId(1);
        participation.setHoursWorked(new BigDecimal("3.5"));
        participation.setConfirmed(true);
        participation.setConfirmedBy("Test Curator");
        LocalDateTime now = LocalDateTime.now();
        participation.setConfirmedAt(now);
        
        assertEquals(1, participation.getId());
        assertEquals(new BigDecimal("3.5"), participation.getHoursWorked());
        assertTrue(participation.getConfirmed());
        assertEquals("Test Curator", participation.getConfirmedBy());
        assertEquals(now, participation.getConfirmedAt());
    }

    @Test
    void shouldFormatToStringCorrectly() {
        Volunteer volunteer = new Volunteer();
        volunteer.setFio("Иванов");
        
        Event event = new Event();
        event.setTitle("Событие");
        
        Participation participation = new Participation();
        participation.setVolunteer(volunteer);
        participation.setEvent(event);
        
        assertEquals("Иванов - Событие", participation.toString());
    }
}
