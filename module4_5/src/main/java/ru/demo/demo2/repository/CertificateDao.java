package ru.demo.demo2.repository;

import org.hibernate.Session;
import org.hibernate.Transaction;
import ru.demo.demo2.model.Certificate;
import java.util.List;

public class CertificateDao extends BaseDao<Certificate> {
    public CertificateDao() { super(Certificate.class); }

    public Certificate findByCertNumber(String certNumber) {
        Session session = getCurrentSession();
        Transaction tx = session.beginTransaction();
        Certificate cert = session.createQuery(
                "FROM Certificate c WHERE c.certNumber = :certNumber", Certificate.class)
                .setParameter("certNumber", certNumber).uniqueResult();
        tx.commit();
        session.close();
        return cert;
    }

    public List<Certificate> findByVolunteerId(Integer volunteerId) {
        Session session = getCurrentSession();
        Transaction tx = session.beginTransaction();
        List<Certificate> items = session.createQuery(
                "FROM Certificate c WHERE c.volunteer.id = :volunteerId ORDER BY c.issuedAt DESC", Certificate.class)
                .setParameter("volunteerId", volunteerId).list();
        tx.commit();
        session.close();
        return items;
    }

    public String generateNextCertNumber() {
        Session session = getCurrentSession();
        Transaction tx = session.beginTransaction();
        Long count = session.createQuery("SELECT COUNT(c) FROM Certificate c", Long.class).uniqueResult();
        tx.commit();
        session.close();
        return String.format("CERT-%d-%03d", java.time.LocalDate.now().getYear(), count + 1);
    }
}
