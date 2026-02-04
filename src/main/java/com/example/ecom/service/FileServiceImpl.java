package com.example.ecom.service;

import com.example.ecom.exceptions.FileStorageException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {

    private static final Logger log = LoggerFactory.getLogger(FileServiceImpl.class);

    @Value("${file.upload-dir}")
    private String uploadDir;

    /**
     * Télécharge un fichier vers le répertoire de téléchargement configuré.
     *
     * @param file Fichier multipart à télécharger.
     * @return Le nom unique du fichier enregistré.
     */
    @Override
    public String uploadFile(MultipartFile file) throws IOException {
        validateFile(file);

        String extension = getExtension(file.getOriginalFilename());
        String uniqueFileName = UUID.randomUUID().toString() + extension;

        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        Path destination = uploadPath.resolve(uniqueFileName).normalize();
        if (!destination.startsWith(uploadPath)) {
            throw new SecurityException("Tentative d'accès non autorisé au système de fichiers !");
        }

        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
        log.info("File '{}' uploaded successfully to {}", uniqueFileName, uploadPath);

        return uniqueFileName;
    }

    /**
     * Supprime un fichier par son nom du répertoire de téléchargement.
     *
     * @param fileName Nom du fichier à supprimer.
     */
    @Override
    public void deleteFile(String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName).normalize();
        Files.deleteIfExists(filePath);
        log.info("File '{}' deleted successfully.", fileName);
    }

    /**
     * Valide le type, la taille et le contenu du fichier.
     */
    public void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new FileStorageException("Le fichier est vide.");
        }

        String contentType = file.getContentType();
        if (contentType == null ||
                !(contentType.equals("image/jpeg") || contentType.equals("image/png"))) {
            throw new FileStorageException("Seules les images JPEG et PNG sont autorisées.");
        }

        if (file.getSize() > 5 * 1024 * 1024) { // 5 Mo maximum
            throw new FileStorageException("La taille du fichier dépasse 5MB.");
        }
    }

    /**
     * Extrait l'extension du fichier en toute sécurité.
     */
    private String getExtension(String originalFileName) {
        if (originalFileName == null || !originalFileName.contains(".")) {
            throw new FileStorageException("Nom de fichier invalide.");
        }
        return originalFileName.substring(originalFileName.lastIndexOf("."));
    }
}
