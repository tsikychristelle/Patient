package com.monApp.Controller;

import com.monApp.Service.PatientQrCodeService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PatientQrCodeServlet extends HttpServlet {
    private final PatientQrCodeService patientQrCodeService = new PatientQrCodeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Integer patientId;
        try {
            patientId = Integer.valueOf(request.getParameter("id"));
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        Path qrCodeFile;
        try {
            qrCodeFile = patientQrCodeService.getQrCodePath(patientId);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        if (!Files.isRegularFile(qrCodeFile) || !Files.isReadable(qrCodeFile)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType("image/jpeg");
        response.setHeader("X-Content-Type-Options", "nosniff");
        Files.copy(qrCodeFile, response.getOutputStream());
    }
}
