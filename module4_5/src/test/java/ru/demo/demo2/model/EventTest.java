package ru.demo.demo2.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class EventTest {

    @Test
    void shouldCreateEventWithAllFields() {
        String title = "Уборка парка";
        LocalDateTime datetime = LocalDateTime.of(2025, 12, 10, 10, 0);
        String location = "Парк Горького";
        EventType eventType = new EventType();
        eventType.setTypeName("Экология");
        String organizer = "Экодвижение";
        
        Event event = new Event(title, datetime, location, eventType, organizer);
        
        assertEquals(title, event.getTitle());
        assertEquals(datetime, event.getDatetime());
        assertEquals(location, event.getLocation());
        assertEquals(eventType, event.getEventType());
        assertEquals(organizer, event.getOrganizer());
    }

    @Test
    void shouldGetTypeNameFromEventType() {
        EventType eventType = new EventType();
        eventType.setTypeName("Соцподдержка");
        
        Event event = new Event();
        event.setEventType(eventType);
        
        assertEquals("Соцподдержка", event.getTypeName());
    }

    @Test
    void shouldReturnEmptyStringWhenEventTypeIsNull() {
        Event event = new Event();
        assertEquals("", event.getTypeName());
    }

    @Test
    void shouldSetAndGetAllProperties() {
        Event event = new Event();
        EventType type = new EventType();
        type.setTypeName("Культура");
        LocalDateTime dt = LocalDateTime.of(2025, 11, 15, 14, 30);
        
        event.setId(1);
        event.setTitle("Концерт");
        event.setDatetime(dt);
        event.setLocation("Театр");
        event.setEventType(type);
        event.setOrganizer("Минкультуры");
        
        assertEquals(1, event.getId());
        assertEquals("Концерт", event.getTitle());
        assertEquals(dt, event.getDatetime());
        assertEquals("Театр", event.getLocation());
        assertEquals(type, event.getEventType());
        assertEquals("Минкультуры", event.getOrganizer());
    }

    @Test
    void shouldFormatToStringCorrectly() {
        EventType type = new EventType();
        type.setTypeName("Спорт");
        
        Event event = new Event();
        event.setTitle("Марафон");
        event.setEventType(type);
        
        assertEquals("Марафон (Спорт)", event.toString());
    }
}
