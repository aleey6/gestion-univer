package ma.dev.gestionuniversite.rest;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.service.AuthService;
import ma.dev.gestionuniversite.service.ExcelService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/excel")
@RequiredArgsConstructor
public class ExcelRestController {

    private final ExcelService  excelService;
    private final AuthService   authService;

    // ── Export ──────────────────────────────────────────────────────────
    @GetMapping("/etudiants/export")
    public void exportEtudiants(HttpServletResponse response, HttpSession session)
            throws IOException {
        if (!authService.isLoggedIn(session)) { response.setStatus(401); return; }
        setExcelResponse(response, "etudiants.xlsx");
        response.getOutputStream().write(excelService.exportEtudiants());
    }

    @GetMapping("/professeurs/export")
    public void exportProfesseurs(HttpServletResponse response, HttpSession session)
            throws IOException {
        if (!authService.isLoggedIn(session)) { response.setStatus(401); return; }
        setExcelResponse(response, "professeurs.xlsx");
        response.getOutputStream().write(excelService.exportProfesseurs());
    }

    // ── Template vide ───────────────────────────────────────────────────
    @GetMapping("/etudiants/template")
    public void downloadEtudiantTemplate(HttpServletResponse response, HttpSession session)
            throws IOException {
        if (!authService.hasRole(session, "ADMIN")) { response.setStatus(403); return; }
        setExcelResponse(response, "template_etudiants.xlsx");
        response.getOutputStream().write(excelService.generateEtudiantTemplate());
    }

    @GetMapping("/professeurs/template")
    public void downloadProfesseurTemplate(HttpServletResponse response, HttpSession session)
            throws IOException {
        if (!authService.hasRole(session, "ADMIN")) { response.setStatus(403); return; }
        setExcelResponse(response, "template_professeurs.xlsx");
        response.getOutputStream().write(excelService.generateProfesseurTemplate());
    }

    // ── Import ──────────────────────────────────────────────────────────
    @PostMapping(value = "/etudiants/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> importEtudiants(@RequestParam("file") MultipartFile file,
                                              HttpSession session) {
        if (!authService.hasRole(session, "ADMIN"))
            return ResponseEntity.status(403).body(Map.of("error", "Accès refusé"));

        if (file.isEmpty())
            return ResponseEntity.badRequest().body(Map.of("error", "Fichier vide"));

        if (!isExcelFile(file))
            return ResponseEntity.badRequest().body(Map.of("error", "Format invalide — .xlsx requis"));

        try {
            ExcelService.ImportResult result = excelService.importEtudiants(file);
            return ResponseEntity.ok(buildResponse(result, "étudiant(s)"));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("error", "Erreur lecture : " + e.getMessage()));
        }
    }

    @PostMapping(value = "/professeurs/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> importProfesseurs(@RequestParam("file") MultipartFile file,
                                                HttpSession session) {
        if (!authService.hasRole(session, "ADMIN"))
            return ResponseEntity.status(403).body(Map.of("error", "Accès refusé"));

        if (file.isEmpty())
            return ResponseEntity.badRequest().body(Map.of("error", "Fichier vide"));

        if (!isExcelFile(file))
            return ResponseEntity.badRequest().body(Map.of("error", "Format invalide — .xlsx requis"));

        try {
            ExcelService.ImportResult result = excelService.importProfesseurs(file);
            return ResponseEntity.ok(buildResponse(result, "professeur(s)"));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(Map.of("error", "Erreur lecture : " + e.getMessage()));
        }
    }

    // ── Helpers ─────────────────────────────────────────────────────────
    private Map<String, Object> buildResponse(ExcelService.ImportResult result, String entity) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("created",     result.created());
        resp.put("skipped",     result.skipped());
        resp.put("autoCreated", result.autoCreated());
        resp.put("messages",    result.messages());
        resp.put("message",
            result.created() + " " + entity + " importé(s) avec succès"
            + (result.autoCreated() > 0
               ? " · " + result.autoCreated() + " entrée(s) créée(s) automatiquement"
               : ""));
        return resp;
    }

    private void setExcelResponse(HttpServletResponse response, String filename) {
        response.setContentType(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
    }

    private boolean isExcelFile(MultipartFile file) {
        String name = file.getOriginalFilename();
        String type = file.getContentType();
        return (name != null && name.endsWith(".xlsx")) ||
               "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet".equals(type);
    }
}
