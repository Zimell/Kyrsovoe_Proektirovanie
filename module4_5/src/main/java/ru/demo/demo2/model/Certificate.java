package ru.demo.demo2.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "certificates")
public class Certificate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "volunteer_id", nullable = false)
    private Volunteer volunteer;
    @Column(name = "from_date", nullable = false)
    private LocalDate fromDate;
    @Column(name = "to_date", nullable = false)
    private LocalDate toDate;
    @Column(name = "total_hours", nullable = false, precision = 6, scale = 1)
    private BigDecimal totalHours;
    @Column(name = "issued_at", nullable = false)
    private LocalDate issuedAt;
    @Column(name = "cert_number", nullable = false, unique = true, length = 50)
    private String certNumber;
    @Column(name = "hash", nullable = false, length = 64)
    private String hash;

    public Certificate() { this.issuedAt = LocalDate.now(); }
    public Certificate(Volunteer volunteer, LocalDate fromDate, LocalDate toDate, 
                       BigDecimal totalHours, String certNumber, String hash) {
        this.volunteer = volunteer;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.totalHours = totalHours;
        this.issuedAt = LocalDate.now();
        this.certNumber = certNumber;
        this.hash = hash;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Volunteer getVolunteer() { return volunteer; }
    public void setVolunteer(Volunteer volunteer) { this.volunteer = volunteer; }
    public String getVolunteerFio() { return volunteer != null ? volunteer.getFio() : ""; }
    public LocalDate getFromDate() { return fromDate; }
    public void setFromDate(LocalDate fromDate) { this.fromDate = fromDate; }
    public LocalDate getToDate() { return toDate; }
    public void setToDate(LocalDate toDate) { this.toDate = toDate; }
    public BigDecimal getTotalHours() { return totalHours; }
    public void setTotalHours(BigDecimal totalHours) { this.totalHours = totalHours; }
    public LocalDate getIssuedAt() { return issuedAt; }
    public void setIssuedAt(LocalDate issuedAt) { this.issuedAt = issuedAt; }
    public String getCertNumber() { return certNumber; }
    public void setCertNumber(String certNumber) { this.certNumber = certNumber; }
    public String getHash() { return hash; }
    public void setHash(String hash) { this.hash = hash; }
    @Override
    public String toString() { return certNumber + " - " + getVolunteerFio(); }
}
