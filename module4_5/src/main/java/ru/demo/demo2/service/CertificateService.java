package ru.demo.demo2.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import ru.demo.demo2.model.Certificate;
import ru.demo.demo2.model.Volunteer;
import ru.demo.demo2.repository.CertificateDao;
import ru.demo.demo2.repository.ParticipationDao;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.List;

public class CertificateService {
    private final CertificateDao certificateDao = new CertificateDao();
    private final ParticipationDao participationDao = new ParticipationDao();

    public List<Certificate> findAll() { return certificateDao.findAll(); }
    public void save(Certificate c) { certificateDao.save(c); }
    public void delete(Certificate c) { certificateDao.delete(c); }
    public Certificate findById(Integer id) { return certificateDao.findById(id); }
    public Certificate findByCertNumber(String num) { return certificateDao.findByCertNumber(num); }
    public List<Certificate> findByVolunteerId(Integer id) { return certificateDao.findByVolunteerId(id); }

    public String canGenerateCertificate(Volunteer v, LocalDate from, LocalDate to) {
        if (!participationDao.allConfirmedForPeriod(v.getId(), from, to))
            return "Не все записи участия за период подтверждены";
        BigDecimal hours = participationDao.sumConfirmedHours(v.getId(), from, to);
        if (hours.compareTo(BigDecimal.ZERO) <= 0)
            return "Нельзя выдать сертификат с total_hours = 0";
        return null;
    }

    public Certificate generateCertificate(Volunteer v, LocalDate from, LocalDate to) throws Exception {
        String error = canGenerateCertificate(v, from, to);
        if (error != null) throw new Exception(error);
        BigDecimal hours = participationDao.sumConfirmedHours(v.getId(), from, to);
        String certNum = certificateDao.generateNextCertNumber();
        String content = v.getFio() + "|" + from + "|" + to + "|" + hours + "|" + certNum;
        String hash = generateSHA256(content);
        Certificate cert = new Certificate(v, from, to, hours, certNum, hash);
        certificateDao.save(cert);
        return cert;
    }

    public boolean verifyCertificate(String certNumber) {
        Certificate cert = certificateDao.findByCertNumber(certNumber);
        if (cert == null) return false;
        String content = cert.getVolunteerFio() + "|" + cert.getFromDate() + "|" + 
                        cert.getToDate() + "|" + cert.getTotalHours() + "|" + cert.getCertNumber();
        return cert.getHash().equals(generateSHA256(content));
    }

    public BufferedImage generateQRCode(Certificate cert) throws Exception {
        String qrContent = cert.getCertNumber() + "|" + cert.getHash();
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix matrix = writer.encode(qrContent, BarcodeFormat.QR_CODE, 200, 200);
        return MatrixToImageWriter.toBufferedImage(matrix);
    }

    private String generateSHA256(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                String h = Integer.toHexString(0xff & b);
                if (h.length() == 1) hex.append('0');
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
