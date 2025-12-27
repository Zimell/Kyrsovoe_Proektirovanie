package ru.demo.demo2.service;

import org.hibernate.Session;
import org.hibernate.Transaction;
import ru.demo.demo2.model.Volunteer;
import ru.demo.demo2.util.HibernateSession;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class StatisticsService {

    public static class VolunteerStats {
        private Integer volunteerId;
        private String volunteerFio;
        private Long eventsCount;
        private BigDecimal confirmedHours;
        private BigDecimal totalHours;

        public VolunteerStats(Integer id, String fio, Long events, BigDecimal confirmed, BigDecimal total) {
            this.volunteerId = id;
            this.volunteerFio = fio;
            this.eventsCount = events;
            this.confirmedHours = confirmed != null ? confirmed : BigDecimal.ZERO;
            this.totalHours = total != null ? total : BigDecimal.ZERO;
        }
        public Integer getVolunteerId() { return volunteerId; }
        public String getVolunteerFio() { return volunteerFio; }
        public Long getEventsCount() { return eventsCount; }
        public BigDecimal getConfirmedHours() { return confirmedHours; }
        public BigDecimal getTotalHours() { return totalHours; }
    }

    public static class MonthlyStats {
        private Integer year;
        private Integer month;
        private BigDecimal hours;

        public MonthlyStats(Integer year, Integer month, BigDecimal hours) {
            this.year = year;
            this.month = month;
            this.hours = hours != null ? hours : BigDecimal.ZERO;
        }
        public Integer getYear() { return year; }
        public Integer getMonth() { return month; }
        public BigDecimal getHours() { return hours; }
        public String getMonthName() {
            String[] m = {"Янв", "Фев", "Мар", "Апр", "Май", "Июн", "Июл", "Авг", "Сен", "Окт", "Ноя", "Дек"};
            return m[month - 1] + " " + year;
        }
    }

    public List<VolunteerStats> getVolunteerStatistics() {
        Session session = HibernateSession.getSessionFactory().openSession();
        Transaction tx = null;
        List<VolunteerStats> stats = new ArrayList<>();
        try {
            tx = session.beginTransaction();

            @SuppressWarnings("unchecked")
            List<Volunteer> volunteers = session.createQuery("FROM Volunteer v ORDER BY v.fio", Volunteer.class).getResultList();

            for (Volunteer v : volunteers) {
                @SuppressWarnings("unchecked")
                List<Object[]> partStats = session.createQuery(
                    "SELECT COUNT(p.id), " +
                    "COALESCE(SUM(CASE WHEN p.confirmed = true THEN p.hoursWorked ELSE 0 END), 0), " +
                    "COALESCE(SUM(p.hoursWorked), 0) " +
                    "FROM Participation p WHERE p.volunteer.id = :vid", Object[].class)
                    .setParameter("vid", v.getId())
                    .getResultList();
                
                if (!partStats.isEmpty()) {
                    Object[] row = partStats.get(0);
                    stats.add(new VolunteerStats(
                        v.getId(),
                        v.getFio(),
                        ((Number)row[0]).longValue(),
                        (BigDecimal)row[1],
                        (BigDecimal)row[2]
                    ));
                } else {
                    stats.add(new VolunteerStats(v.getId(), v.getFio(), 0L, BigDecimal.ZERO, BigDecimal.ZERO));
                }
            }
            
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException("Ошибка при загрузке статистики: " + e.getMessage(), e);
        } finally {
            session.close();
        }
        return stats;
    }

    public List<MonthlyStats> getMonthlyStats(Integer volunteerId) {
        Session session = HibernateSession.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        @SuppressWarnings("unchecked")
        List<Object[]> results = session.createQuery(
                "SELECT YEAR(e.datetime), MONTH(e.datetime), SUM(p.hoursWorked) " +
                "FROM Participation p JOIN p.event e WHERE p.volunteer.id = :vid AND p.confirmed = true " +
                "GROUP BY YEAR(e.datetime), MONTH(e.datetime) ORDER BY YEAR(e.datetime), MONTH(e.datetime)")
                .setParameter("vid", volunteerId).list();
        tx.commit();
        session.close();
        List<MonthlyStats> stats = new ArrayList<>();
        for (Object[] r : results)
            stats.add(new MonthlyStats((Integer)r[0], (Integer)r[1], (BigDecimal)r[2]));
        return stats;
    }
}
