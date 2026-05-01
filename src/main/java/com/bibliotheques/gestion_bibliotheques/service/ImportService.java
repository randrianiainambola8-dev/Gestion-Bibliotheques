package com.bibliotheques.gestion_bibliotheques.service;

import com.bibliotheques.gestion_bibliotheques.model.Etudiant;
import com.bibliotheques.gestion_bibliotheques.model.Livre;
import com.bibliotheques.gestion_bibliotheques.repository.EtudiantRepository;
import com.bibliotheques.gestion_bibliotheques.repository.LivreRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ImportService {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private LivreRepository livreRepository;

    // Lire une cellule comme String
    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }

    // Import étudiants depuis Excel
    public int importEtudiants(MultipartFile file) throws IOException {
        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);
        List<Etudiant> etudiants = new ArrayList<>();
        int count = 0;

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            try {
                Etudiant e = new Etudiant();
                e.setNomEtudiant(getCellValue(row.getCell(0)));
                e.setPrenomEtudiant(getCellValue(row.getCell(1)));
                e.setEmail(getCellValue(row.getCell(2)));
                e.setTelephone(getCellValue(row.getCell(3)));
                e.setFiliere(getCellValue(row.getCell(4)));
                e.setNiveau(getCellValue(row.getCell(5)));
                e.setEtablissement(getCellValue(row.getCell(6)));
                e.setAdresse(getCellValue(row.getCell(7)));
                e.setActif(true);

                if (!e.getNomEtudiant().isEmpty() && !e.getEmail().isEmpty()) {
                    if (!etudiantRepository.existsByEmail(e.getEmail())) {
                        etudiants.add(e);
                        count++;
                    }
                }
            } catch (Exception ex) {
                System.out.println("Erreur ligne " + i + " : " + ex.getMessage());
            }
        }

        etudiantRepository.saveAll(etudiants);
        workbook.close();
        return count;
    }

    // Import livres depuis Excel
    public int importLivres(MultipartFile file) throws IOException {
        Workbook workbook = new XSSFWorkbook(file.getInputStream());
        Sheet sheet = workbook.getSheetAt(0);
        List<Livre> livres = new ArrayList<>();
        int count = 0;

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            try {
                Livre l = new Livre();
                l.setTitre(getCellValue(row.getCell(0)));
                l.setAuteur(getCellValue(row.getCell(1)));
                l.setIsbn(getCellValue(row.getCell(2)));
                l.setEditeur(getCellValue(row.getCell(3)));
                l.setAnnee(Integer.parseInt(getCellValue(row.getCell(4))));
                l.setCategorie(getCellValue(row.getCell(5)));
                l.setQteTotal(Integer.parseInt(getCellValue(row.getCell(6))));
                l.setQteDisponible(Integer.parseInt(getCellValue(row.getCell(7))));

                if (!l.getTitre().isEmpty()) {
                    livres.add(l);
                    count++;
                }
            } catch (Exception ex) {
                System.out.println("Erreur ligne " + i + " : " + ex.getMessage());
            }
        }

        livreRepository.saveAll(livres);
        workbook.close();
        return count;
    }
}