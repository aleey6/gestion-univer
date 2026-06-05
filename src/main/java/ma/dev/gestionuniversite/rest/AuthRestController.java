package ma.dev.gestionuniversite.rest;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.User;
import ma.dev.gestionuniversite.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body, HttpSession session) {
        boolean ok = authService.login(body.get("username"), body.get("password"), session);
        if (!ok)
            return ResponseEntity.status(401).body(Map.of("error", "Identifiants incorrects"));
        return ResponseEntity.ok(buildUserResponse(authService.getConnectedUser(session)));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        authService.logout(session);
        return ResponseEntity.ok(Map.of("message", "Déconnecté"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        if (!authService.isLoggedIn(session))
            return ResponseEntity.status(401).body(Map.of("error", "Non connecté"));
        return ResponseEntity.ok(buildUserResponse(authService.getConnectedUser(session)));
    }

    /**
     * Construit la réponse utilisateur avec nom/prenom du profil lié.
     * Évite le @JsonIgnore sur User.professeur et User.etudiant.
     */
    private Map<String, Object> buildUserResponse(User user) {
        Map<String, Object> res = new HashMap<>();
        res.put("id",       user.getId());
        res.put("username", user.getUsername());
        res.put("email",    user.getEmail());
        res.put("role",     user.getRole());

        // Profil lié — Professeur
        if (user.getProfesseur() != null) {
            Map<String, Object> prof = new HashMap<>();
            prof.put("id",        user.getProfesseur().getId());
            prof.put("nom",       user.getProfesseur().getNom());
            prof.put("prenom",    user.getProfesseur().getPrenom());
            prof.put("specialite",user.getProfesseur().getSpecialite());
            res.put("professeur", prof);
        }

        // Profil lié — Étudiant
        if (user.getEtudiant() != null) {
            Map<String, Object> etud = new HashMap<>();
            etud.put("id",     user.getEtudiant().getId());
            etud.put("nom",    user.getEtudiant().getNom());
            etud.put("prenom", user.getEtudiant().getPrenom());
            etud.put("cne",    user.getEtudiant().getCne());
            res.put("etudiant", etud);
        }

        return res;
    }
}
