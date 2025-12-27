package ru.demo.demo2.service;

import org.junit.jupiter.api.Test;
import ru.demo.demo2.model.Event;
import ru.demo.demo2.model.Participation;
import ru.demo.demo2.model.Volunteer;
import ru.demo.demo2.repository.EventDao;
import ru.demo.demo2.repository.VolunteerDao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParticipationServiceTest {
    private final ParticipationService service = new ParticipationService();
    private final VolunteerDao volunteerDao = new VolunteerDao();
    private final EventDao eventDao = new EventDao();

    @Test
    void shouldFindAllParticipations() {
        List<Participation> result = service.findAll();
        assertNotNull(result);
    }

    @Test
    void shouldFindUnconfirmedParticipations() {
        List<Participation> result = service.findUnconfirmed();
        assertNotNull(result);
        for (Participation p : result) {
            assertFalse(p.getConfirmed());
        }
    }

    @Test
    void shouldFindParticipationsByVolunteerId() {
        List<Volunteer> volunteers = volunteerDao.findAll();
        if (!volunteers.isEmpty()) {
            Volunteer v = volunteers.get(0);
            List<Participation> result = service.findByVolunteerId(v.getId());
            assertNotNull(result);
            for (Participation p : result) {
                assertEquals(v.getId(), p.getVolunteer().getId());
            }
        }
    }

    @Test
    void shouldConfirmParticipation() {
        List<Participation> unconfirmed = service.findUnconfirmed();
        if (!unconfirmed.isEmpty()) {
            Participation p = unconfirmed.get(0);
            Integer id = p.getId();
            
            service.confirm(p, "Test Curator");
            
            Participation confirmed = service.findById(id);
            assertTrue(confirmed.getConfirmed());
            assertEquals("Test Curator", confirmed.getConfirmedBy());
            assertNotNull(confirmed.getConfirmedAt());
        }
    }

    @Test
    void shouldSaveNewParticipation() {
        List<Volunteer> volunteers = volunteerDao.findAll();
        List<Event> events = eventDao.findAll();
        
        if (!volunteers.isEmpty() && !events.isEmpty()) {
            // Ищем комбинацию волонтера и события, которой еще нет
            Volunteer v = null;
            Event e = null;
            boolean foundUnique = false;
            
            for (Volunteer volunteer : volunteers) {
                for (Event event : events) {
                    List<Participation> existing = service.findByVolunteerId(volunteer.getId());
                    boolean exists = false;
                    for (Participation p : existing) {
                        if (p.getEvent().getId().equals(event.getId())) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        v = volunteer;
                        e = event;
                        foundUnique = true;
                        break;
                    }
                }
                if (foundUnique) break;
            }
            
            if (foundUnique) {
                Participation p = new Participation();
                p.setVolunteer(v);
                p.setEvent(e);
                p.setHoursWorked(new BigDecimal("5.0"));
                p.setConfirmed(false);
                
                try {
                    service.save(p);
                    assertNotNull(p.getId());
                    
                    // Cleanup
                    service.delete(p);
                } catch (Exception ex) {
                    fail("Failed to save participation: " + ex.getMessage());
                }
            } else {
                // Все комбинации заняты - пропускаем тест
                assertTrue(true);
            }
        }
    }

    @Test
    void shouldUpdateParticipation() {
        List<Participation> participations = service.findAll();
        if (!participations.isEmpty()) {
            Participation p = participations.get(0);
            BigDecimal oldHours = p.getHoursWorked();
            BigDecimal newHours = oldHours.add(new BigDecimal("1.0"));
            
            p.setHoursWorked(newHours);
            service.update(p);
            
            Participation updated = service.findById(p.getId());
            assertEquals(newHours, updated.getHoursWorked());
            
            // Restore original value
            p.setHoursWorked(oldHours);
            service.update(p);
        }
    }

    @Test
    void shouldHaveVolunteerAndEvent() {
        List<Participation> participations = service.findAll();
        if (!participations.isEmpty()) {
            Participation p = participations.get(0);
            assertNotNull(p.getVolunteer());
            assertNotNull(p.getEvent());
            assertNotNull(p.getVolunteerFio());
            assertNotNull(p.getEventTitle());
        }
    }

    @Test
    void shouldHaveValidHoursWorked() {
        List<Participation> participations = service.findAll();
        for (Participation p : participations) {
            assertNotNull(p.getHoursWorked());
            assertTrue(p.getHoursWorked().compareTo(BigDecimal.ZERO) >= 0);
        }
    }

    @Test
    void shouldHaveConfirmationDetailsWhenConfirmed() {
        List<Participation> participations = service.findAll();
        for (Participation p : participations) {
            if (p.getConfirmed()) {
                assertNotNull(p.getConfirmedBy());
                assertNotNull(p.getConfirmedAt());
            }
        }
    }

    @Test
    void shouldSetConfirmedAtToCurrentTime() {
        List<Participation> unconfirmed = service.findUnconfirmed();
        if (!unconfirmed.isEmpty()) {
            Participation p = unconfirmed.get(0);
            LocalDateTime before = LocalDateTime.now();
            
            service.confirm(p, "Test Curator");
            
            LocalDateTime after = LocalDateTime.now();
            Participation confirmed = service.findById(p.getId());
            
            assertTrue(confirmed.getConfirmedAt().isAfter(before.minusSeconds(1)));
            assertTrue(confirmed.getConfirmedAt().isBefore(after.plusSeconds(1)));
        }
    }
}
