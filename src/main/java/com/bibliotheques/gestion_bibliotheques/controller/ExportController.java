package com.bibliotheques.gestion_bibliotheques.controller;

import com.bibliotheques.gestion_bibliotheques.service.ExportService;
import com.bibliotheques.gestion_bibliotheques.service.ImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import org.apache.poi.ss.usermodel.Workbook;


@Controller
@RequestMapping("/export")
public class ExportController {

    @Autowired
    private ExportService exportService;

    @Autowired
    private ImportService importService;

    // Export étudiants
    @GetMapping("/etudiants")
    public ResponseEntity<byte[]> exportEtudiants() throws Exception {
        byte[] data = exportService.exportEtudiants();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=etudiants_" + LocalDate.now() + ".xlsx")
            .contentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(data);
    }

    // Export livres
    @GetMapping("/livres")
    public ResponseEntity<byte[]> exportLivres() throws Exception {
        byte[] data = exportService.exportLivres();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=livres_" + LocalDate.now() + ".xlsx")
            .contentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(data);
    }

    // Export emprunts
    @GetMapping("/emprunts")
    public ResponseEntity<byte[]> exportEmprunts() throws Exception {
        byte[] data = exportService.exportEmprunts();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=emprunts_" + LocalDate.now() + ".xlsx")
            .contentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(data);
    }

    // Import étudiants
    @PostMapping("/import/etudiants")
    public String importEtudiants(@RequestParam("file") MultipartFile file,
                                   RedirectAttributes redirectAttributes) {
        try {
            int count = importService.importEtudiants(file);
            redirectAttributes.addFlashAttribute("success",
                count + " étudiant(s) importé(s) avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                "Erreur lors de l'import : " + e.getMessage());
        }
        return "redirect:/etudiants";
    }

    // Import livres
    @PostMapping("/import/livres")
    public String importLivres(@RequestParam("file") MultipartFile file,
                                RedirectAttributes redirectAttributes) {
        try {
            int count = importService.importLivres(file);
            redirectAttributes.addFlashAttribute("success",
                count + " livre(s) importé(s) avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                "Erreur lors de l'import : " + e.getMessage());
        }
        return "redirect:/livres";
    }
    @GetMapping("/modele/etudiants")
public ResponseEntity<byte[]> modeleEtudiants() throws Exception {
   Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
   org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("Étudiants");
   org.apache.poi.ss.usermodel.Row header = sheet.createRow(0);
    String[] columns = {"Nom", "Prénom", "Email", "Téléphone",
                        "Filière", "Niveau", "Établissement", "Adresse"};
    for (int i = 0; i < columns.length; i++) {
        header.createCell(i).setCellValue(columns[i]);
        sheet.setColumnWidth(i, 5000);
    }
    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
      workbook.write(out);
      workbook.close();
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=modele_etudiants.xlsx")
        .contentType(MediaType.parseMediaType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
        .body(out.toByteArray());
}

    @GetMapping("/modele/livres")
    public ResponseEntity<byte[]> modeleLivres() throws Exception {
        Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
        org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("Livres");
        org.apache.poi.ss.usermodel.Row header = sheet.createRow(0);
        String[] columns = {"Titre", "Auteur", "ISBN", "Éditeur",
                            "Année", "Catégorie", "Qté Total", "Qté Disponible"};
        for (int i = 0; i < columns.length; i++) {
           header.createCell(i).setCellValue(columns[i]);
           sheet.setColumnWidth(i, 5000);
        }
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            workbook.write(out);
            workbook.close();
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=modele_livres.xlsx")
            .contentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(out.toByteArray());
    }
}