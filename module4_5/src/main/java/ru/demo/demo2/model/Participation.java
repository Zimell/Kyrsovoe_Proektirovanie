package ru.demo.demo2.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "participations")
public class Participation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "volunteer_id", nullable = false)
    private Volunteer volunteer;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;
    @Column(name = "hours_worked", nullable = false, precision = 4, scale = 1)
    private BigDecimal hoursWorked;
    @Column(name = "confirmed", nullable = false)
    private Boolean confirmed = false;
    @Column(name = "confirmed_by", length = 200)
    private String confirmedBy;
    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    public Participation() {}
    public Participation(Volunteer volunteer, Event event, BigDecimal hoursWorked) {
        this.volunteer = volunteer;
        this.event = event;
        this.hoursWorked = hoursWorked;
        this.confirmed = false;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Volunteer getVolunteer() { return volunteer; }
    public void setVolunteer(Volunteer volunteer) { this.volunteer = volunteer; }
    public String getVolunteerFio() { return volunteer != null ? volunteer.getFio() : ""; }
    public Event getEvent() { return event; }
    public void setEvent(Event event) { this.event = event; }
    public String getEventTitle() { return event != null ? event.getTitle() : ""; }
    public BigDecimal getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(BigDecimal hoursWorked) { this.hoursWorked = hoursWorked; }
    public Boolean getConfirmed() { return confirmed; }
    public void setConfirmed(Boolean confirmed) { this.confirmed = confirmed; }
    public String getConfirmedBy() { return confirmedBy; }
    public void setConfirmedBy(String confirmedBy) { this.confirmedBy = confirmedBy; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }

    public void confirm(String curatorName) {
        this.confirmed = true;
        this.confirmedBy = curatorName;
        this.confirmedAt = LocalDateTime.now();
    }
    @Override
    public String toString() { return getVolunteerFio() + " - " + getEventTitle(); }
}
