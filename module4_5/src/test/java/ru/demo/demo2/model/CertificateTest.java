package ru.demo.demo2.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CertificateTest {

    @Test
    void shouldCreateCertificateWithAllFields() {
        Volunteer volunteer = new Volunteer();
        volunteer.setId(1);
        volunteer.setFio("Иванов Иван");
        
        LocalDate from = LocalDate.of(2025, 10, 1);
        LocalDate to = LocalDate.of(2025, 12, 1);
        BigDecimal hours = new BigDecimal("50.5");
        String certNumber = "CERT-2025-00001";
        String hash = "abc123";
        
        Certificate cert = new Certificate(volunteer, from, to, hours, certNumber, hash);
        
        assertEquals(volunteer, cert.getVolunteer());
        assertEquals(from, cert.getFromDate());
        assertEquals(to, cert.getToDate());
        assertEquals(hours, cert.getTotalHours());
        assertEquals(certNumber, cert.getCertNumber());
        assertEquals(hash, cert.getHash());
        assertNotNull(cert.getIssuedAt());
    }

    @Test
    void shouldSetIssuedAtToCurrentDate() {
        Certificate cert = new Certificate();
        assertNotNull(cert.getIssuedAt());
        assertEquals(LocalDate.now(), cert.getIssuedAt());
    }

    @Test
    void shouldGetVolunteerFioFromVolunteer() {
        Volunteer volunteer = new Volunteer();
        volunteer.setFio("Петрова Анна");
        
        Certificate cert = new Certificate();
        cert.setVolunteer(volunteer);
        
        assertEquals("Петрова Анна", cert.getVolunteerFio());
    }

    @Test
    void shouldReturnEmptyStringWhenVolunteerIsNull() {
        Certificate cert = new Certificate();
        assertEquals("", cert.getVolunteerFio());
    }

    @Test
    void shouldSetAndGetAllProperties() {
        Certificate cert = new Certificate();
        
        Volunteer volunteer = new Volunteer();
        volunteer.setFio("Test");
        
        cert.setId(1);
        cert.setVolunteer(volunteer);
        cert.setFromDate(LocalDate.of(2025, 1, 1));
        cert.setToDate(LocalDate.of(2025, 12, 31));
        cert.setTotalHours(new BigDecimal("100.0"));
        cert.setIssuedAt(LocalDate.of(2025, 12, 31));
        cert.setCertNumber("CERT-001");
        cert.setHash("hash123");
        
        assertEquals(1, cert.getId());
        assertEquals(volunteer, cert.getVolunteer());
        assertEquals(LocalDate.of(2025, 1, 1), cert.getFromDate());
        assertEquals(LocalDate.of(2025, 12, 31), cert.getToDate());
        assertEquals(new BigDecimal("100.0"), cert.getTotalHours());
        assertEquals(LocalDate.of(2025, 12, 31), cert.getIssuedAt());
        assertEquals("CERT-001", cert.getCertNumber());
        assertEquals("hash123", cert.getHash());
    }

    @Test
    void shouldValidateDateRange() {
        Certificate cert = new Certificate();
        LocalDate from = LocalDate.of(2025, 1, 1);
        LocalDate to = LocalDate.of(2025, 12, 31);
        
        cert.setFromDate(from);
        cert.setToDate(to);
        
        assertTrue(cert.getFromDate().isBefore(cert.getToDate()) || 
                  cert.getFromDate().equals(cert.getToDate()));
    }

    @Test
    void shouldHavePositiveTotalHours() {
        Certificate cert = new Certificate();
        BigDecimal hours = new BigDecimal("25.5");
        cert.setTotalHours(hours);
        
        assertTrue(cert.getTotalHours().compareTo(BigDecimal.ZERO) > 0);
    }
}
