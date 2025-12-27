package ru.demo.demo2.model;

import jakarta.persistence.*;

@Entity
@Table(name = "event_types")
public class EventType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "type_name", nullable = false, unique = true, length = 100)
    private String typeName;

    public EventType() {}
    public EventType(String typeName) { this.typeName = typeName; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTypeName() { return typeName; }
    public void setTypeName(String typeName) { this.typeName = typeName; }
    @Override
    public String toString() { return typeName; }
}
