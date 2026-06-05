package ma.dev.gestionuniversite.rest;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.*;
import ma.dev.gestionuniversite.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AdminRestController {

    private final AuthService       authService;
    private final ProfesseurService professeurService;
    private final FiliereService    filiereService;
    private final ModuleService     moduleService;
    private final CoursService      coursService;
    private final SeanceService     seanceService;
    private final AbsenceService    absenceService;
    private final AnneeUnivService  anneeUnivService;
    private final TypeService       typeService;
    private final UserService       userService;
    private final NoteService       noteService;

    private boolean isAdmin(HttpSession s)    { return authService.hasRole(s, "ADMIN"); }
    private boolean isLoggedIn(HttpSession s) { return authService.isLoggedIn(s); }
    private ResponseEntity<?> unauthorized()  { return ResponseEntity.status(401).body(Map.of("error", "Non authentifié")); }
    private ResponseEntity<?> forbidden()     { return ResponseEntity.status(403).body(Map.of("error", "Accès refusé")); }

    // ══ PROFESSEURS ════════════════════════════════════════════════════════
    @GetMapping("/api/professeurs")
    public ResponseEntity<?> getProfesseurs(HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(professeurService.findAll()); }
    @GetMapping("/api/professeurs/{id}")
    public ResponseEntity<?> getProfesseur(@PathVariable Long id, HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(professeurService.findById(id)); }
    @PostMapping("/api/professeurs")
    public ResponseEntity<?> createProfesseur(@RequestBody Professeur p, HttpSession s) { if (!isAdmin(s)) return forbidden(); professeurService.save(p); return ResponseEntity.ok(p); }
    @PutMapping("/api/professeurs/{id}")
    public ResponseEntity<?> updateProfesseur(@PathVariable Long id, @RequestBody Professeur p, HttpSession s) { if (!isAdmin(s)) return forbidden(); p.setId(id); professeurService.save(p); return ResponseEntity.ok(p); }
    @DeleteMapping("/api/professeurs/{id}")
    public ResponseEntity<?> deleteProfesseur(@PathVariable Long id, HttpSession s) { if (!isAdmin(s)) return forbidden(); professeurService.deleteById(id); return ResponseEntity.ok(Map.of("message", "Supprimé")); }

    // ══ FILIÈRES ═══════════════════════════════════════════════════════════
    @GetMapping("/api/filieres")
    public ResponseEntity<?> getFilieres(HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(filiereService.findAll()); }
    @GetMapping("/api/filieres/{id}")
    public ResponseEntity<?> getFiliere(@PathVariable Long id, HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(filiereService.findById(id)); }
    @PostMapping("/api/filieres")
    public ResponseEntity<?> createFiliere(@RequestBody Filiere f, HttpSession s) { if (!isAdmin(s)) return forbidden(); filiereService.save(f); return ResponseEntity.ok(f); }
    @PutMapping("/api/filieres/{id}")
    public ResponseEntity<?> updateFiliere(@PathVariable Long id, @RequestBody Filiere f, HttpSession s) { if (!isAdmin(s)) return forbidden(); f.setId(id); filiereService.save(f); return ResponseEntity.ok(f); }
    @DeleteMapping("/api/filieres/{id}")
    public ResponseEntity<?> deleteFiliere(@PathVariable Long id, HttpSession s) { if (!isAdmin(s)) return forbidden(); filiereService.deleteById(id); return ResponseEntity.ok(Map.of("message", "Supprimé")); }
    @PostMapping("/api/filieres/{filiereId}/etudiants/{etudiantId}")
    public ResponseEntity<?> addEtudiantToFiliere(@PathVariable Long filiereId, @PathVariable Long etudiantId, HttpSession s) { if (!isAdmin(s)) return forbidden(); filiereService.addEtudiant(filiereId, etudiantId); return ResponseEntity.ok(Map.of("message", "Ajouté")); }
    @GetMapping("/api/filieres/{filiereId}/etudiants")
    public ResponseEntity<?> getEtudiantsFiliere(@PathVariable Long filiereId, HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(filiereService.getEtudiants(filiereId)); }
    @DeleteMapping("/api/filieres/{filiereId}/etudiants/{etudiantId}")
    public ResponseEntity<?> removeEtudiantFromFiliere(@PathVariable Long filiereId, @PathVariable Long etudiantId, HttpSession s) { if (!isAdmin(s)) return forbidden(); filiereService.removeEtudiant(etudiantId); return ResponseEntity.ok(Map.of("message", "Retiré")); }

    // ══ MODULES ════════════════════════════════════════════════════════════
    @GetMapping("/api/modules")
    public ResponseEntity<?> getModules(HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(moduleService.findAll()); }
    @GetMapping("/api/modules/{id}")
    public ResponseEntity<?> getModule(@PathVariable Long id, HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(moduleService.findById(id)); }
    @PostMapping("/api/modules")
    public ResponseEntity<?> createModule(@RequestBody ModuleEntity m, HttpSession s) { if (!isAdmin(s)) return forbidden(); moduleService.save(m); return ResponseEntity.ok(m); }
    @PutMapping("/api/modules/{id}")
    public ResponseEntity<?> updateModule(@PathVariable Long id, @RequestBody ModuleEntity m, HttpSession s) { if (!isAdmin(s)) return forbidden(); m.setId(id); moduleService.save(m); return ResponseEntity.ok(m); }
    @DeleteMapping("/api/modules/{id}")
    public ResponseEntity<?> deleteModule(@PathVariable Long id, HttpSession s) { if (!isAdmin(s)) return forbidden(); moduleService.deleteById(id); return ResponseEntity.ok(Map.of("message", "Supprimé")); }

    // ══ COURS ══════════════════════════════════════════════════════════════
    @GetMapping("/api/cours")
    public ResponseEntity<?> getCours(HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(coursService.findAll()); }
    @GetMapping("/api/cours/{id}")
    public ResponseEntity<?> getCour(@PathVariable Long id, HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(coursService.findById(id)); }
    @PostMapping("/api/cours")
    public ResponseEntity<?> createCours(@RequestBody Cours c, HttpSession s) { if (!isAdmin(s)) return forbidden(); coursService.save(c); return ResponseEntity.ok(c); }
    @PutMapping("/api/cours/{id}")
    public ResponseEntity<?> updateCours(@PathVariable Long id, @RequestBody Cours c, HttpSession s) { if (!isAdmin(s)) return forbidden(); c.setId(id); coursService.save(c); return ResponseEntity.ok(c); }
    @DeleteMapping("/api/cours/{id}")
    public ResponseEntity<?> deleteCours(@PathVariable Long id, HttpSession s) { if (!isAdmin(s)) return forbidden(); coursService.deleteById(id); return ResponseEntity.ok(Map.of("message", "Supprimé")); }

    // ══ TYPES ══════════════════════════════════════════════════════════════
    @GetMapping("/api/types")
    public ResponseEntity<?> getTypes(HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(typeService.findAll()); }
    @GetMapping("/api/types/{id}")
    public ResponseEntity<?> getType(@PathVariable Long id, HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(typeService.findById(id)); }
    @PostMapping("/api/types")
    public ResponseEntity<?> createType(@RequestBody Type t, HttpSession s) { if (!isAdmin(s)) return forbidden(); typeService.save(t); return ResponseEntity.ok(t); }
    @PutMapping("/api/types/{id}")
    public ResponseEntity<?> updateType(@PathVariable Long id, @RequestBody Type t, HttpSession s) { if (!isAdmin(s)) return forbidden(); t.setId(id); typeService.save(t); return ResponseEntity.ok(t); }
    @DeleteMapping("/api/types/{id}")
    public ResponseEntity<?> deleteType(@PathVariable Long id, HttpSession s) { if (!isAdmin(s)) return forbidden(); typeService.deleteById(id); return ResponseEntity.ok(Map.of("message", "Supprimé")); }

    // ══ ANNÉES ═════════════════════════════════════════════════════════════
    @GetMapping("/api/annees")
    public ResponseEntity<?> getAnnees(HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(anneeUnivService.findAll()); }
    @GetMapping("/api/annees/{id}")
    public ResponseEntity<?> getAnnee(@PathVariable Long id, HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(anneeUnivService.findById(id)); }
    @PostMapping("/api/annees")
    public ResponseEntity<?> createAnnee(@RequestBody AnneeUniv a, HttpSession s) { if (!isAdmin(s)) return forbidden(); anneeUnivService.save(a); return ResponseEntity.ok(a); }
    @PutMapping("/api/annees/{id}")
    public ResponseEntity<?> updateAnnee(@PathVariable Long id, @RequestBody AnneeUniv a, HttpSession s) { if (!isAdmin(s)) return forbidden(); a.setId(id); anneeUnivService.save(a); return ResponseEntity.ok(a); }
    @DeleteMapping("/api/annees/{id}")
    public ResponseEntity<?> deleteAnnee(@PathVariable Long id, HttpSession s) { if (!isAdmin(s)) return forbidden(); anneeUnivService.deleteById(id); return ResponseEntity.ok(Map.of("message", "Supprimé")); }

    // ══ SÉANCES ════════════════════════════════════════════════════════════
    // ORDRE CRITIQUE : mes-seances AVANT {id} — sinon Spring capture "mes-seances" comme id

    @GetMapping("/api/seances/mes-seances")
    public ResponseEntity<?> getMesSeances(HttpSession s) {
        if (!authService.hasRole(s, "PROFESSEUR")) return forbidden();
        var prof = authService.getConnectedUser(s).getProfesseur();
        if (prof == null) return ResponseEntity.ok(java.util.List.of());
        // SeanceDto avec nbAbsences calculé en SQL — pas de @JsonIgnore
        return ResponseEntity.ok(seanceService.findByProfesseur(prof.getId()));
    }

    @GetMapping("/api/seances")
    public ResponseEntity<?> getSeances(HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(seanceService.findAll()); }

    @GetMapping("/api/seances/{id}")
    public ResponseEntity<?> getSeance(@PathVariable Long id, HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(seanceService.findById(id)); }

    @PostMapping("/api/seances")
    public ResponseEntity<?> createSeance(@RequestBody Seance seance, HttpSession s) { if (!isAdmin(s)) return forbidden(); seanceService.save(seance); return ResponseEntity.ok(seance); }
    @PutMapping("/api/seances/{id}")
    public ResponseEntity<?> updateSeance(@PathVariable Long id, @RequestBody Seance seance, HttpSession s) { if (!isAdmin(s)) return forbidden(); seance.setId(id); seanceService.save(seance); return ResponseEntity.ok(seance); }
    @DeleteMapping("/api/seances/{id}")
    public ResponseEntity<?> deleteSeance(@PathVariable Long id, HttpSession s) { if (!isAdmin(s)) return forbidden(); seanceService.deleteById(id); return ResponseEntity.ok(Map.of("message", "Supprimé")); }

    // ══ ABSENCES — ADMIN : consultation uniquement ════════════════════════
    // Gestion : exclusivement par le PROFESSEUR

    // ORDRE CRITIQUE : mes-absences AVANT {id}
    @GetMapping("/api/absences/mes-absences")
    public ResponseEntity<?> getMesAbsences(HttpSession s) {
        if (!authService.hasRole(s, "ETUDIANT")) return forbidden();
        var etudiant = authService.getConnectedUser(s).getEtudiant();
        if (etudiant == null) return ResponseEntity.ok(java.util.List.of());
        return ResponseEntity.ok(absenceService.findByEtudiant(etudiant.getId()));
    }

    @GetMapping("/api/absences")
    public ResponseEntity<?> getAbsences(HttpSession s) { if (!isAdmin(s)) return forbidden(); return ResponseEntity.ok(absenceService.findAll()); }

    // ══ NOTES ══════════════════════════════════════════════════════════════
    // ORDRE CRITIQUE : mes-notes AVANT module/{moduleId}
    @GetMapping("/api/notes/mes-notes")
    public ResponseEntity<?> getMesNotes(HttpSession s) {
        if (!authService.hasRole(s, "ETUDIANT")) return forbidden();
        var etudiant = authService.getConnectedUser(s).getEtudiant();
        if (etudiant == null) return ResponseEntity.ok(java.util.List.of());
        return ResponseEntity.ok(noteService.findByEtudiant(etudiant.getId()));
    }

    @GetMapping("/api/notes/module/{moduleId}")
    public ResponseEntity<?> getNotesByModule(@PathVariable Long moduleId, HttpSession s) { if (!isLoggedIn(s)) return unauthorized(); return ResponseEntity.ok(noteService.findByModule(moduleId)); }

    @PostMapping("/api/notes")
    public ResponseEntity<?> saveNote(@RequestBody Note note, HttpSession s) { if (!authService.hasRole(s, "PROFESSEUR") && !isAdmin(s)) return forbidden(); noteService.save(note); return ResponseEntity.ok(note); }
    @DeleteMapping("/api/notes/{id}")
    public ResponseEntity<?> deleteNote(@PathVariable Long id, HttpSession s) { if (!authService.hasRole(s, "PROFESSEUR") && !isAdmin(s)) return forbidden(); noteService.deleteById(id); return ResponseEntity.ok(Map.of("message", "Supprimé")); }

    // ══ USERS ══════════════════════════════════════════════════════════════
    @GetMapping("/api/users")
    public ResponseEntity<?> getUsers(HttpSession s) { if (!isAdmin(s)) return forbidden(); return ResponseEntity.ok(userService.findAll()); }
    @GetMapping("/api/users/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id, HttpSession s) { if (!isAdmin(s)) return forbidden(); return ResponseEntity.ok(userService.findById(id)); }

    @PostMapping("/api/users")
    public ResponseEntity<?> createUser(@RequestBody Map<String, Object> body, HttpSession s) {
        if (!isAdmin(s)) return forbidden();
        Long profilId = null;
        Object pid = body.get("profilId");
        if (pid != null) profilId = Long.parseLong(pid.toString());
        userService.createUser(
            (String) body.get("username"), (String) body.get("email"),
            (String) body.get("password"), (String) body.get("roleName"), profilId);
        return ResponseEntity.ok(Map.of("message", "Compte créé avec succès"));
    }

    @PutMapping("/api/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession s) {
        if (!isAdmin(s)) return forbidden();
        Long profilId = null;
        Object pid = body.get("profilId");
        if (pid != null) profilId = Long.parseLong(pid.toString());
        userService.updateUser(id, (String) body.get("username"), (String) body.get("email"),
            (String) body.get("roleName"), profilId);
        return ResponseEntity.ok(Map.of("message", "Mis à jour"));
    }

    @DeleteMapping("/api/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id, HttpSession s) { if (!isAdmin(s)) return forbidden(); userService.deleteById(id); return ResponseEntity.ok(Map.of("message", "Supprimé")); }

    // ══ PROFIL ═════════════════════════════════════════════════════════════
    @PutMapping("/api/profil")
    public ResponseEntity<?> updateProfil(@RequestBody Map<String, String> body, HttpSession session) {
        if (!isLoggedIn(session)) return unauthorized();
        User user = authService.getConnectedUser(session);
        userService.updateUser(user.getId(), body.get("username"), body.get("email"), user.getRole().getName());
        return ResponseEntity.ok(Map.of("message", "Profil mis à jour"));
    }

    @PostMapping("/api/profil/password")
    public ResponseEntity<?> changePassword(@RequestBody Map<String, String> body, HttpSession session) {
        if (!isLoggedIn(session)) return unauthorized();
        User user = authService.getConnectedUser(session);
        boolean ok = userService.changePassword(user.getId(), body.get("ancienMdp"), body.get("nouveauMdp"));
        if (!ok) return ResponseEntity.status(400).body(Map.of("error", "Ancien mot de passe incorrect"));
        return ResponseEntity.ok(Map.of("message", "Mot de passe modifié"));
    }
}
