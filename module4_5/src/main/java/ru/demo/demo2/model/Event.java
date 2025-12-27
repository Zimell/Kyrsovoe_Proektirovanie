package ru.demo.demo2.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "title", nullable = false, length = 200)
    private String title;
    @Column(name = "datetime", nullable = false)
    private LocalDateTime datetime;
    @Column(name = "location", nullable = false, length = 300)
    private String location;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "type_id", nullable = false)
    private EventType eventType;
    @Column(name = "organizer", nullable = false, length = 200)
    private String organizer;

    public Event() {}
    public Event(String title, LocalDateTime datetime, String location, EventType eventType, String organizer) {
        this.title = title;
        this.datetime = datetime;
        this.location = location;
        this.eventType = eventType;
        this.organizer = organizer;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public LocalDateTime getDatetime() { return datetime; }
    public void setDatetime(LocalDateTime datetime) { this.datetime = datetime; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public EventType getEventType() { return eventType; }
    public void setEventType(EventType eventType) { this.eventType = eventType; }
    public String getTypeName() { return eventType != null ? eventType.getTypeName() : ""; }
    public String getOrganizer() { return organizer; }
    public void setOrganizer(String organizer) { this.organizer = organizer; }
    @Override
    public String toString() { return title + " (" + getTypeName() + ")"; }
}
