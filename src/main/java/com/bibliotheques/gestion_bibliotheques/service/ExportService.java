package com.bibliotheques.gestion_bibliotheques.service;

import com.bibliotheques.gestion_bibliotheques.model.Emprunt;
import com.bibliotheques.gestion_bibliotheques.model.Etudiant;
import com.bibliotheques.gestion_bibliotheques.model.Livre;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ExportService {
    
    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private LivreService livreService;

    @Autowired
    private EmpruntService empruntService;

    // Style header commun
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = workbook.createFont();
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setBold(true);
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    // Style données
    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    // Export étudiants
    public byte[] exportEtudiants() throws IOException {
        List<Etudiant> etudiants = etudiantService.getAllEtudiants();
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Étudiants");

        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);

        // En-têtes
        Row header = sheet.createRow(0);
        String[] columns = {"ID", "Nom", "Prénom", "Email", "Téléphone",
                            "Filière", "Niveau", "Établissement", "Adresse", "Statut"};
        for (int i = 0; i < columns.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        // Données
        int rowNum = 1;
        for (Etudiant e : etudiants) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(e.getIdEtudiant());
            row.createCell(1).setCellValue(e.getNomEtudiant());
            row.createCell(2).setCellValue(e.getPrenomEtudiant() != null ? e.getPrenomEtudiant() : "");
            row.createCell(3).setCellValue(e.getEmail());
            row.createCell(4).setCellValue(e.getTelephone());
            row.createCell(5).setCellValue(e.getFiliere());
            row.createCell(6).setCellValue(e.getNiveau());
            row.createCell(7).setCellValue(e.getEtablissement());
            row.createCell(8).setCellValue(e.getAdresse());
            row.createCell(9).setCellValue(e.isActif() ? "Actif" : "Inactif");
            for (int i = 0; i < columns.length; i++) {
                row.getCell(i).setCellStyle(dataStyle);
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();
        return out.toByteArray();
    }

    // Export livres
    public byte[] exportLivres() throws IOException {
        List<Livre> livres = livreService.getAllLivres();
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Livres");

        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);

        Row header = sheet.createRow(0);
        String[] columns = {"ID", "Titre", "Auteur", "ISBN", "Éditeur",
                            "Année", "Catégorie", "Qté Total", "Qté Disponible"};
        for (int i = 0; i < columns.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        int rowNum = 1;
        for (Livre l : livres) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(l.getIdLivre());
            row.createCell(1).setCellValue(l.getTitre());
            row.createCell(2).setCellValue(l.getAuteur());
            row.createCell(3).setCellValue(l.getIsbn() != null ? l.getIsbn() : "");
            row.createCell(4).setCellValue(l.getEditeur() != null ? l.getEditeur() : "");
            row.createCell(5).setCellValue(l.getAnnee());
            row.createCell(6).setCellValue(l.getCategorie() != null ? l.getCategorie() : "");
            row.createCell(7).setCellValue(l.getQteTotal());
            row.createCell(8).setCellValue(l.getQteDisponible());
            for (int i = 0; i < columns.length; i++) {
                row.getCell(i).setCellStyle(dataStyle);
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();
        return out.toByteArray();
    }

    // Export emprunts
    public byte[] exportEmprunts() throws IOException {
        List<Emprunt> emprunts = empruntService.getAllEmprunts();
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Emprunts");

        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);

        Row header = sheet.createRow(0);
        String[] columns = {"ID", "Étudiant", "Email", "Livre",
                            "Date emprunt", "Date retour prévue",
                            "Date retour effective", "Jours retard", "Statut"};
        for (int i = 0; i < columns.length; i++) {
            Cell cell = header.createCell(i);
            cell.setCellValue(columns[i]);
            cell.setCellStyle(headerStyle);
            sheet.setColumnWidth(i, 5000);
        }

        int rowNum = 1;
        for (Emprunt em : emprunts) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(em.getIdEmprunt());
            row.createCell(1).setCellValue(
                em.getEtudiant().getNomEtudiant() + " " + em.getEtudiant().getPrenomEtudiant());
            row.createCell(2).setCellValue(em.getEtudiant().getEmail());
            row.createCell(3).setCellValue(em.getLivre().getTitre());
            row.createCell(4).setCellValue(em.getDateEmprunt().toString());
            row.createCell(5).setCellValue(em.getDatePrevue().toString());
            row.createCell(6).setCellValue(
                em.getDateEffective() != null ? em.getDateEffective().toString() : "—");
            row.createCell(7).setCellValue(em.getJourRetard());
            row.createCell(8).setCellValue(em.getStatut());
            for (int i = 0; i < columns.length; i++) {
                row.getCell(i).setCellStyle(dataStyle);
            }
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();
        return out.toByteArray();
    }

}
