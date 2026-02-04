package com.example.ecom.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import xyz.capybara.clamav.ClamavClient;
import xyz.capybara.clamav.commands.scan.result.ScanResult;

import jakarta.annotation.PostConstruct;
import java.io.IOException;

@Service
public class VirusScanService {

    private ClamavClient clamavClient;

    @Value("${clamav.host:localhost}")
    private String clamavHost;

    @Value("${clamav.port:3310}")
    private int clamavPort;

    @Value("${clamav.enabled:true}")
    private boolean clamavEnabled;

    @PostConstruct
    public void init() {
        if (clamavEnabled) {
            try {
                this.clamavClient = new ClamavClient(clamavHost, clamavPort);
                // Test de connexion
                clamavClient.ping();
                System.out.println("ClamAV connected successfully");
            } catch (Exception e) {
                System.err.println("Failed to connect to ClamAV: " + e.getMessage());
                this.clamavClient = null;
            }
        }
    }

    public boolean scanFile(MultipartFile file) throws IOException {
        if (!clamavEnabled || clamavClient == null) {
            System.out.println("ClamAV is disabled or not available");
            return true; // Accepter le fichier si ClamAV n'est pas disponible
        }

        if (file == null || file.isEmpty()) {
            return true;
        }

        try {
            ScanResult result = clamavClient.scan(file.getInputStream());
            return result instanceof ScanResult.OK;
        } catch (Exception e) {
            System.err.println("Scan error: " + e.getMessage());
            return false; // Rejeter en cas d'erreur
        }
    }
}