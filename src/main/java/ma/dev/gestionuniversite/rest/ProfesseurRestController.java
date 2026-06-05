package ma.dev.gestionuniversite.rest;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.*;
import ma.dev.gestionuniversite.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/professeur")
@RequiredArgsConstructor
public class ProfesseurRestController {

    private final AuthService     authService;
    private final CoursService    coursService;
    private final NoteService     noteService;
    private final EtudiantService etudiantService;
    private final AbsenceService  absenceService;
    private final SeanceService   seanceService;

    private boolean isProf(HttpSession s) { return authService.hasRole(s, "PROFESSEUR"); }
    private ResponseEntity<?> forbidden()    { return ResponseEntity.status(403).body(Map.of("error", "Accès refusé")); }

    // ══ COURS ═══════════════════════════════════════════════════════════
    @GetMapping("/mes-cours")
    public ResponseEntity<?> getMesCours(HttpSession s) {
        if (!isProf(s)) return forbidden();
        Professeur prof = authService.getConnectedUser(s).getProfesseur();
        if (prof == null) return ResponseEntity.ok(List.of());
        return ResponseEntity.ok(coursService.findByProfesseur(prof.getId()));
    }

    @PostMapping("/cours")
    public ResponseEntity<?> createCours(@RequestBody Cours cours, HttpSession s) {
        if (!isProf(s)) return forbidden();
        cours.setProfesseur(authService.getConnectedUser(s).getProfesseur());
        coursService.save(cours);
        return ResponseEntity.ok(cours);
    }

    @PutMapping("/cours/{id}")
    public ResponseEntity<?> updateCours(@PathVariable Long id,
                                          @RequestBody Cours cours, HttpSession s) {
        if (!isProf(s)) return forbidden();
        Cours existing = coursService.findById(id);
        Professeur prof = authService.getConnectedUser(s).getProfesseur();
        if (existing.getProfesseur() == null || !existing.getProfesseur().getId().equals(prof.getId()))
            return forbidden();
        cours.setId(id);
        cours.setProfesseur(prof);
        coursService.save(cours);
        return ResponseEntity.ok(cours);
    }

    @DeleteMapping("/cours/{id}")
    public ResponseEntity<?> deleteCours(@PathVariable Long id, HttpSession s) {
        if (!isProf(s)) return forbidden();
        Cours existing = coursService.findById(id);
        Professeur prof = authService.getConnectedUser(s).getProfesseur();
        if (existing.getProfesseur() == null || !existing.getProfesseur().getId().equals(prof.getId()))
            return forbidden();
        coursService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Supprimé"));
    }

    /**
     * Le professeur peut modifier UNIQUEMENT la description de son cours.
     * Si le cours n'a pas encore de professeur assigné, on l'assigne automatiquement.
     */
    @PatchMapping("/cours/{id}/description")
    public ResponseEntity<?> updateDescription(@PathVariable Long id,
                                                @RequestBody Map<String, String> body,
                                                HttpSession s) {
        if (!isProf(s)) return forbidden();
        Cours existing = coursService.findById(id);
        Professeur prof = authService.getConnectedUser(s).getProfesseur();
        if (prof == null) return forbidden();

        // Si le cours a un autre prof assigné, refuser
        if (existing.getProfesseur() != null
                && !existing.getProfesseur().getId().equals(prof.getId())) {
            return forbidden();
        }

        // Mettre à jour la description (et assigner le prof si pas encore fait)
        existing.setDescription(body.get("description"));
        if (existing.getProfesseur() == null) {
            existing.setProfesseur(prof);
        }
        coursService.save(existing);
        return ResponseEntity.ok(Map.of("message", "Description mise à jour"));
    }

    // ══ NOTES ═══════════════════════════════════════════════════════════
    @GetMapping("/notes/module/{moduleId}")
    public ResponseEntity<?> getNotesByModule(@PathVariable Long moduleId, HttpSession s) {
        if (!isProf(s)) return forbidden();
        return ResponseEntity.ok(noteService.findByModuleWithEtudiants(moduleId));
    }

    @PostMapping("/notes")
    public ResponseEntity<?> saveNote(@RequestBody Note note, HttpSession s) {
        if (!isProf(s)) return forbidden();
        noteService.saveOrUpdate(note);
        return ResponseEntity.ok(note);
    }

    @PutMapping("/notes/{id}")
    public ResponseEntity<?> updateNote(@PathVariable Long id,
                                         @RequestBody Note note, HttpSession s) {
        if (!isProf(s)) return forbidden();
        note.setId(id);
        noteService.saveOrUpdate(note);
        return ResponseEntity.ok(note);
    }

    @DeleteMapping("/notes/{id}")
    public ResponseEntity<?> deleteNote(@PathVariable Long id, HttpSession s) {
        if (!isProf(s)) return forbidden();
        noteService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Supprimé"));
    }

    // ══ ÉTUDIANTS DU MODULE ══════════════════════════════════════════════
    @GetMapping("/modules/{moduleId}/etudiants")
    public ResponseEntity<?> getEtudiantsParModule(@PathVariable Long moduleId, HttpSession s) {
        if (!isProf(s) && !authService.hasRole(s, "ADMIN")) return forbidden();
        return ResponseEntity.ok(etudiantService.findByModuleFiliere(moduleId));
    }

    // ══ ABSENCES ═════════════════════════════════════════════════════════

    /**
     * Absences d'une séance spécifique — pour voir qui est absent.
     */
    @GetMapping("/seances/{seanceId}/absences")
    public ResponseEntity<?> getAbsencesBySeance(@PathVariable Long seanceId, HttpSession s) {
        if (!isProf(s)) return forbidden();
        return ResponseEntity.ok(absenceService.findBySeance(seanceId));
    }

    /**
     * Étudiants de la séance (via le module du cours).
     */
    @GetMapping("/seances/{seanceId}/etudiants")
    public ResponseEntity<?> getEtudiantsBySeance(@PathVariable Long seanceId, HttpSession s) {
        if (!isProf(s)) return forbidden();
        Seance seance = seanceService.findById(seanceId);
        if (seance.getCours() == null || seance.getCours().getModule() == null)
            return ResponseEntity.ok(List.of());
        return ResponseEntity.ok(
            etudiantService.findByModuleFiliere(seance.getCours().getModule().getId())
        );
    }

    /**
     * Marquer / mettre à jour les absences d'une séance.
     * Body : liste des IDs étudiants absents.
     * Les absents non présents dans la liste sont retirés (présents).
     */
    @PostMapping("/seances/{seanceId}/absences")
    public ResponseEntity<?> marquerAbsences(@PathVariable Long seanceId,
                                              @RequestBody List<Long> absentsIds,
                                              HttpSession s) {
        if (!isProf(s)) return forbidden();

        Seance seance = seanceService.findById(seanceId);
        Professeur prof = authService.getConnectedUser(s).getProfesseur();

        // Vérifier que la séance appartient au prof connecté
        if (seance.getProfesseur() == null || !seance.getProfesseur().getId().equals(prof.getId()))
            return forbidden();

        // Supprimer toutes les absences existantes pour cette séance
        absenceService.findBySeance(seanceId)
                .forEach(a -> absenceService.deleteById(a.getId()));

        // Recréer les absences pour les étudiants absents
        List<Etudiant> absents = absentsIds.stream()
                .map(etudiantService::findById)
                .toList();
        absenceService.marquerAbsences(seance, absents);

        return ResponseEntity.ok(Map.of(
            "message", absents.size() + " absence(s) enregistrée(s)",
            "count",   absents.size()
        ));
    }

    /**
     * Supprimer une absence individuelle (marquer présent après coup).
     */
    @DeleteMapping("/absences/{id}")
    public ResponseEntity<?> deleteAbsence(@PathVariable Long id, HttpSession s) {
        if (!isProf(s)) return forbidden();
        absenceService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Absence supprimée"));
    }
}
