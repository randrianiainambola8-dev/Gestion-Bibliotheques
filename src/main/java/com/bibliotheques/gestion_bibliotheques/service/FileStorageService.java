package com.bibliotheques.gestion_bibliotheques.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    
   // Le uploadDir doit correspondre exactement
    private final String uploadDir = System.getProperty("user.home") 
                                 + "/bibliotheque-uploads/etudiants/";

    public String sauvegarderPhoto(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;

        // Vérifier le type de fichier
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Le fichier doit être une image !");
        }

        // Vérifier la taille (max 5MB)
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new RuntimeException("L'image ne doit pas dépasser 5MB !");
        }

        // Générer un nom unique
        String extension = file.getOriginalFilename()
            .substring(file.getOriginalFilename().lastIndexOf("."));
        String nomFichier = UUID.randomUUID().toString() + extension;

        // Créer le dossier si nécessaire
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Sauvegarder le fichier
        Path filePath = uploadPath.resolve(nomFichier);
        Files.copy(file.getInputStream(), filePath,
            StandardCopyOption.REPLACE_EXISTING);
        
        System.out.println("=== Photo sauvegardée : " + filePath.toAbsolutePath());
        System.out.println("=== URL d'accès : /uploads/etudiants/" + nomFichier);

        return nomFichier;
    }

    public void supprimerPhoto(String nomFichier) {
        if (nomFichier == null || nomFichier.isEmpty()) return;
        try {
            Path filePath = Paths.get(uploadDir).resolve(nomFichier);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            System.out.println("Erreur suppression photo : " + e.getMessage());
        }
    }
}