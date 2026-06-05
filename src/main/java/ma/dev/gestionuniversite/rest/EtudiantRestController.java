package ma.dev.gestionuniversite.rest;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.Etudiant;
import ma.dev.gestionuniversite.service.AuthService;
import ma.dev.gestionuniversite.service.EtudiantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/etudiants")
@RequiredArgsConstructor
public class EtudiantRestController {

    private final EtudiantService etudiantService;
    private final AuthService     authService;

    @GetMapping
    public ResponseEntity<List<Etudiant>> findAll(HttpSession session) {
        if (!authService.isLoggedIn(session))
            return ResponseEntity.status(401).build();
        return ResponseEntity.ok(etudiantService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Etudiant> findById(@PathVariable Long id, HttpSession session) {
        if (!authService.isLoggedIn(session))
            return ResponseEntity.status(401).build();
        return ResponseEntity.ok(etudiantService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Etudiant> create(@RequestBody Etudiant etudiant,
                                           HttpSession session) {
        if (!authService.hasRole(session, "ADMIN"))
            return ResponseEntity.status(403).build();
        etudiantService.save(etudiant);
        return ResponseEntity.ok(etudiant);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Etudiant> update(@PathVariable Long id,
                                           @RequestBody Etudiant etudiant,
                                           HttpSession session) {
        if (!authService.hasRole(session, "ADMIN"))
            return ResponseEntity.status(403).build();
        etudiant.setId(id);
        etudiantService.save(etudiant);
        return ResponseEntity.ok(etudiant);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session) {
        if (!authService.hasRole(session, "ADMIN"))
            return ResponseEntity.status(403).build();
        etudiantService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Supprimé"));
    }
}
