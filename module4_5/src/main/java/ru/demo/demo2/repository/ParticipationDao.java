package ru.demo.demo2.repository;

import org.hibernate.Session;
import org.hibernate.Transaction;
import ru.demo.demo2.model.Participation;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ParticipationDao extends BaseDao<Participation> {
    public ParticipationDao() { super(Participation.class); }

    public List<Participation> findByVolunteerId(Integer volunteerId) {
        Session session = getCurrentSession();
        Transaction tx = session.beginTransaction();
        List<Participation> items = session.createQuery(
                "FROM Participation p WHERE p.volunteer.id = :volunteerId", Participation.class)
                .setParameter("volunteerId", volunteerId).list();
        tx.commit();
        session.close();
        return items;
    }

    public List<Participation> findUnconfirmed() {
        Session session = getCurrentSession();
        Transaction tx = session.beginTransaction();
        List<Participation> items = session.createQuery(
                "FROM Participation p WHERE p.confirmed = false", Participation.class).list();
        tx.commit();
        session.close();
        return items;
    }

    public boolean allConfirmedForPeriod(Integer volunteerId, LocalDate fromDate, LocalDate toDate) {
        Session session = getCurrentSession();
        Transaction tx = session.beginTransaction();
        Long count = session.createQuery(
                "SELECT COUNT(p) FROM Participation p WHERE p.volunteer.id = :volunteerId " +
                "AND p.confirmed = false AND p.event.datetime >= :fromDate AND p.event.datetime <= :toDate", Long.class)
                .setParameter("volunteerId", volunteerId)
                .setParameter("fromDate", fromDate.atStartOfDay())
                .setParameter("toDate", toDate.plusDays(1).atStartOfDay()).uniqueResult();
        tx.commit();
        session.close();
        return count == 0;
    }

    public BigDecimal sumConfirmedHours(Integer volunteerId, LocalDate fromDate, LocalDate toDate) {
        Session session = getCurrentSession();
        Transaction tx = session.beginTransaction();
        BigDecimal sum = session.createQuery(
                "SELECT COALESCE(SUM(p.hoursWorked), 0) FROM Participation p " +
                "WHERE p.volunteer.id = :volunteerId AND p.confirmed = true " +
                "AND p.event.datetime >= :fromDate AND p.event.datetime <= :toDate", BigDecimal.class)
                .setParameter("volunteerId", volunteerId)
                .setParameter("fromDate", fromDate.atStartOfDay())
                .setParameter("toDate", toDate.plusDays(1).atStartOfDay()).uniqueResult();
        tx.commit();
        session.close();
        return sum != null ? sum : BigDecimal.ZERO;
    }
}
