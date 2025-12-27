package ru.demo.demo2.service;

import ru.demo.demo2.model.Participation;
import ru.demo.demo2.repository.ParticipationDao;
import java.time.LocalDateTime;
import java.util.List;

public class ParticipationService {
    private final ParticipationDao participationDao = new ParticipationDao();

    public List<Participation> findAll() { return participationDao.findAll(); }
    public void save(Participation p) { participationDao.save(p); }
    public void update(Participation p) { participationDao.update(p); }
    public void delete(Participation p) { participationDao.delete(p); }
    public Participation findById(Integer id) { return participationDao.findById(id); }
    public List<Participation> findUnconfirmed() { return participationDao.findUnconfirmed(); }
    public List<Participation> findByVolunteerId(Integer id) { return participationDao.findByVolunteerId(id); }

    public void confirm(Participation p, String curatorName) {
        p.setConfirmed(true);
        p.setConfirmedBy(curatorName);
        p.setConfirmedAt(LocalDateTime.now());
        participationDao.update(p);
    }
}
