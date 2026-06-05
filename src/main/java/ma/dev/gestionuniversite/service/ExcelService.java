package ma.dev.gestionuniversite.service;

import ma.dev.gestionuniversite.entity.*;
import ma.dev.gestionuniversite.repository.*;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelService {

    private final EtudiantRepository   etudiantRepository;
    private final ProfesseurRepository  professeurRepository;
    private final FiliereRepository     filiereRepository;
    private final AnneeUnivRepository   anneeUnivRepository;

    // ══════════════════════════════════════════════════════════════════
    // EXPORT ÉTUDIANTS
    // ══════════════════════════════════════════════════════════════════
    public byte[] exportEtudiants() throws IOException {
        List<Etudiant> etudiants = etudiantRepository.findAllWithDetails();

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Étudiants");

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle   = createDataStyle(workbook);
            CellStyle altStyle    = createAltStyle(workbook);

            String[] headers = { "ID", "Nom", "Prénom", "CNE", "Filière", "Année Universitaire" };
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            headerRow.setHeightInPoints(22);

            int rowNum = 1;
            for (Etudiant e : etudiants) {
                Row row   = sheet.createRow(rowNum);
                CellStyle style = (rowNum % 2 == 0) ? altStyle : dataStyle;
                row.setHeightInPoints(18);

                String filiere = (e.getFiliere()   != null) ? e.getFiliere().getNom()     : "";
                String annee   = (e.getAnneeUniv() != null) ? e.getAnneeUniv().getAnnee() : "";

                createCell(row, 0, String.valueOf(e.getId()), style);
                createCell(row, 1, e.getNom(),                style);
                createCell(row, 2, e.getPrenom(),             style);
                createCell(row, 3, e.getCne(),                style);
                createCell(row, 4, filiere,                   style);
                createCell(row, 5, annee,                     style);
                rowNum++;
            }

            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            sheet.createFreezePane(0, 1);
            if (rowNum > 1)
                sheet.setAutoFilter(new CellRangeAddress(0, rowNum - 1, 0, headers.length - 1));

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // EXPORT PROFESSEURS
    // ══════════════════════════════════════════════════════════════════
    public byte[] exportProfesseurs() throws IOException {
        List<Professeur> professeurs = professeurRepository.findAll();

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Professeurs");

            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle   = createDataStyle(workbook);
            CellStyle altStyle    = createAltStyle(workbook);

            String[] headers = { "ID", "Nom", "Prénom", "Spécialité" };
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            headerRow.setHeightInPoints(22);

            int rowNum = 1;
            for (Professeur p : professeurs) {
                Row row = sheet.createRow(rowNum);
                CellStyle style = (rowNum % 2 == 0) ? altStyle : dataStyle;
                row.setHeightInPoints(18);
                createCell(row, 0, String.valueOf(p.getId()), style);
                createCell(row, 1, p.getNom(),                style);
                createCell(row, 2, p.getPrenom(),             style);
                createCell(row, 3, p.getSpecialite(),         style);
                rowNum++;
            }

            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            sheet.createFreezePane(0, 1);
            if (rowNum > 1)
                sheet.setAutoFilter(new CellRangeAddress(0, rowNum - 1, 0, headers.length - 1));

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // IMPORT ÉTUDIANTS
    // Si la filière ou l'année n'existent pas → créées automatiquement
    // ══════════════════════════════════════════════════════════════════
    @Transactional
    public ImportResult importEtudiants(MultipartFile file) throws IOException {
        int created = 0, skipped = 0;
        List<String> errors  = new ArrayList<>();
        List<String> created_items = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                // Ignorer ligne complètement vide
                if (isRowEmpty(row)) continue;

                try {
                    String nom    = getCellValue(row, 0);
                    String prenom = getCellValue(row, 1);
                    String cne    = getCellValue(row, 2);
                    String filNom = getCellValue(row, 3);
                    String anneeV = getCellValue(row, 4);

                    // Validation champs obligatoires
                    if (nom.isBlank() || prenom.isBlank() || cne.isBlank()) {
                        errors.add("Ligne " + (i + 1) + " : nom, prénom ou CNE manquant");
                        skipped++; continue;
                    }

                    // Doublon CNE
                    if (etudiantRepository.existsByCne(cne)) {
                        errors.add("Ligne " + (i + 1) + " : CNE « " + cne + " » déjà existant (ignoré)");
                        skipped++; continue;
                    }

                    Etudiant etudiant = new Etudiant();
                    etudiant.setNom(nom);
                    etudiant.setPrenom(prenom);
                    etudiant.setCne(cne);

                    // ── Filière : cherche ou crée ──────────────────────
                    if (!filNom.isBlank()) {
                        Filiere filiere = filiereRepository.findByNom(filNom)
                                .orElseGet(() -> {
                                    // N'existe pas → on crée
                                    Filiere f = new Filiere();
                                    f.setNom(filNom);
                                    Filiere saved = filiereRepository.save(f);
                                    created_items.add("Filière créée : « " + filNom + " »");
                                    return saved;
                                });
                        etudiant.setFiliere(filiere);
                    }

                    // ── Année universitaire : cherche ou crée ──────────
                    if (!anneeV.isBlank()) {
                        AnneeUniv annee = anneeUnivRepository.findByAnnee(anneeV)
                                .orElseGet(() -> {
                                    // N'existe pas → on crée
                                    AnneeUniv a = new AnneeUniv();
                                    a.setAnnee(anneeV);
                                    AnneeUniv saved = anneeUnivRepository.save(a);
                                    created_items.add("Année créée : « " + anneeV + " »");
                                    return saved;
                                });
                        etudiant.setAnneeUniv(annee);
                    }

                    etudiantRepository.save(etudiant);
                    created++;

                } catch (Exception e) {
                    errors.add("Ligne " + (i + 1) + " : erreur — " + e.getMessage());
                    skipped++;
                }
            }
        }

        // Ajouter les créations automatiques aux infos retournées
        List<String> allMessages = new ArrayList<>(created_items);
        allMessages.addAll(errors);

        return new ImportResult(created, skipped, allMessages, created_items.size());
    }

    // ══════════════════════════════════════════════════════════════════
    // IMPORT PROFESSEURS
    // ══════════════════════════════════════════════════════════════════
    @Transactional
    public ImportResult importProfesseurs(MultipartFile file) throws IOException {
        int created = 0, skipped = 0;
        List<String> errors = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                if (isRowEmpty(row)) continue;

                try {
                    String nom        = getCellValue(row, 0);
                    String prenom     = getCellValue(row, 1);
                    String specialite = getCellValue(row, 2);

                    if (nom.isBlank() || prenom.isBlank() || specialite.isBlank()) {
                        errors.add("Ligne " + (i + 1) + " : nom, prénom ou spécialité manquant");
                        skipped++; continue;
                    }

                    Professeur prof = new Professeur();
                    prof.setNom(nom);
                    prof.setPrenom(prenom);
                    prof.setSpecialite(specialite);
                    professeurRepository.save(prof);
                    created++;

                } catch (Exception e) {
                    errors.add("Ligne " + (i + 1) + " : erreur — " + e.getMessage());
                    skipped++;
                }
            }
        }
        return new ImportResult(created, skipped, errors, 0);
    }

    // ══════════════════════════════════════════════════════════════════
    // TEMPLATES VIDES
    // ══════════════════════════════════════════════════════════════════
    public byte[] generateEtudiantTemplate() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Étudiants");
            CellStyle headerStyle  = createHeaderStyle(workbook);
            CellStyle exampleStyle = createExampleStyle(workbook);
            CellStyle noteStyle    = createNoteStyle(workbook);

            String[] headers = { "Nom *", "Prénom *", "CNE *", "Filière", "Année Universitaire" };
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 6000);
            }
            headerRow.setHeightInPoints(22);

            // Ligne d'exemple
            Row ex = sheet.createRow(1);
            createCell(ex, 0, "Alami",             exampleStyle);
            createCell(ex, 1, "Mohammed",           exampleStyle);
            createCell(ex, 2, "G140001234",         exampleStyle);
            createCell(ex, 3, "Génie Informatique", exampleStyle);
            createCell(ex, 4, "2024-2025",          exampleStyle);

            // Note informative
            Row noteRow = sheet.createRow(3);
            Cell noteCell = noteRow.createCell(0);
            noteCell.setCellValue(
                "ℹ️ Note : Si la filière ou l'année n'existe pas en base, elle sera créée automatiquement.");
            noteCell.setCellStyle(noteStyle);
            sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, 4));

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] generateProfesseurTemplate() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Professeurs");
            CellStyle headerStyle  = createHeaderStyle(workbook);
            CellStyle exampleStyle = createExampleStyle(workbook);

            String[] headers = { "Nom *", "Prénom *", "Spécialité *" };
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 6000);
            }
            headerRow.setHeightInPoints(22);

            Row ex = sheet.createRow(1);
            createCell(ex, 0, "Benali",        exampleStyle);
            createCell(ex, 1, "Fatima",        exampleStyle);
            createCell(ex, 2, "Mathématiques", exampleStyle);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // HELPERS PRIVÉS
    // ══════════════════════════════════════════════════════════════════

    /** Vérifie si une ligne Excel est complètement vide */
    private boolean isRowEmpty(Row row) {
        for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
            Cell cell = row.getCell(c);
            if (cell != null && cell.getCellType() != CellType.BLANK
                    && !getCellValue(row, c).isBlank()) {
                return false;
            }
        }
        return true;
    }

    private void createCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    private String getCellValue(Row row, int col) {
        Cell cell = row.getCell(col, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING  -> cell.getStringCellValue().trim();
            case NUMERIC -> {
                double d = cell.getNumericCellValue();
                yield d == Math.floor(d) ? String.valueOf((long) d) : String.valueOf(d);
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default      -> "";
        };
    }

    private CellStyle createHeaderStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.INDIGO.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDataStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        return style;
    }

    private CellStyle createAltStyle(Workbook wb) {
        CellStyle style = createDataStyle(wb);
        style.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    private CellStyle createExampleStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setItalic(true);
        font.setColor(IndexedColors.GREY_50_PERCENT.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.LEMON_CHIFFON.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.DASHED);
        style.setBorderTop(BorderStyle.DASHED);
        style.setBorderLeft(BorderStyle.DASHED);
        style.setBorderRight(BorderStyle.DASHED);
        return style;
    }

    private CellStyle createNoteStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setItalic(true);
        font.setColor(IndexedColors.DARK_BLUE.getIndex());
        font.setFontHeightInPoints((short) 9);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return style;
    }

    // ── Record résultat import ─────────────────────────────────────────
    // created      = nb étudiants/profs créés
    // skipped      = nb lignes ignorées (erreur ou doublon)
    // messages     = liste des erreurs + créations automatiques
    // autoCreated  = nb de filières/années créées automatiquement
    public record ImportResult(int created, int skipped,
                               List<String> messages, int autoCreated) {}
}
