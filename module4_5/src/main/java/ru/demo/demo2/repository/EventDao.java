package ru.demo.demo2.repository;

import ru.demo.demo2.model.Event;

public class EventDao extends BaseDao<Event> {
    public EventDao() { super(Event.class); }
}
