package com.monApp.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.monApp.Entity.Patient;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class PatientQrCodeService {
    private static final int QR_CODE_SIZE = 300;

    private static final String DEFAULT_PAGE_PATH = "/fiche.php?id=";

    private final Path storageDirectory;
    private final String patientPageBaseUrl;
    private final String patientPagePath;

    public PatientQrCodeService() {
        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("spring.properties")) {
            if (input == null) {
                throw new IllegalStateException("Fichier spring.properties introuvable");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire spring.properties", e);
        }

        String storagePath = properties.getProperty("patient.qr.storage-dir");
        String baseUrl = properties.getProperty("patient.qr.base-url");
        String pagePath = properties.getProperty("patient.qr.page-path", DEFAULT_PAGE_PATH);
        if (storagePath == null || storagePath.isBlank() || baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("Configurer patient.qr.storage-dir et patient.qr.base-url");
        }
        if (!baseUrl.startsWith("http://") && !baseUrl.startsWith("https://")) {
            throw new IllegalStateException("patient.qr.base-url doit commencer par http:// ou https://");
        }
        if (pagePath == null || pagePath.isBlank()) {
            pagePath = DEFAULT_PAGE_PATH;
        }

        this.storageDirectory = Path.of(storagePath);
        this.patientPageBaseUrl = baseUrl.replaceAll("/+$", "");
        this.patientPagePath = pagePath;
    }

    public void ensureQrCode(Patient patient) throws IOException, WriterException {
        if (patient.getId() == null) {
            throw new IllegalArgumentException("Le patient doit être enregistré avant de créer son QR code");
        }

        Path qrCodeFile = getQrCodePath(patient.getId());
        if (Files.isRegularFile(qrCodeFile) && Files.size(qrCodeFile) > 0) {
            return;
        }

        Files.createDirectories(qrCodeFile.getParent());
        String patientPageUrl = patientPageBaseUrl + patientPagePath + patient.getId();
        BitMatrix matrix = new QRCodeWriter().encode(
                patientPageUrl,
                BarcodeFormat.QR_CODE,
                QR_CODE_SIZE,
                QR_CODE_SIZE
        );
        MatrixToImageWriter.writeToPath(matrix, "jpg", qrCodeFile);
    }

    public Path getQrCodePath(Integer patientId) {
        if (patientId == null || patientId <= 0) {
            throw new IllegalArgumentException("Identifiant de patient invalide");
        }
        return storageDirectory.resolve(patientId.toString())
                .resolve("qrcode")
                .resolve("patient-" + patientId + ".jpg");
    }
}
