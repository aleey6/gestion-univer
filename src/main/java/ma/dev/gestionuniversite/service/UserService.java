package ma.dev.gestionuniversite.service;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.*;
import ma.dev.gestionuniversite.repository.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository        userRepository;
    private final RoleRepository        roleRepository;
    private final EtudiantRepository    etudiantRepository;
    private final ProfesseurRepository  professeurRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public List<User> findAll()                { return userRepository.findAll(); }
    public List<User> findByRoleName(String r) { return userRepository.findByRoleName(r); }
    public boolean usernameExists(String u)    { return userRepository.findByUsername(u).isPresent(); }
    public boolean emailExists(String e)       { return userRepository.findByEmail(e).isPresent(); }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User introuvable : " + id));
    }

    // ── Création ─────────────────────────────────────────────────────────
    @Transactional
    public User createUser(String username, String email,
                           String rawPassword, String roleName, Long profilId) {
        if (usernameExists(username))
            throw new IllegalArgumentException("Le nom d'utilisateur « " + username + " » est déjà utilisé.");
        if (emailExists(email))
            throw new IllegalArgumentException("L'email « " + email + " » est déjà utilisé.");

        var role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Rôle introuvable : " + roleName));

        User user = userRepository.save(User.builder()
                .username(username).email(email)
                .password(passwordEncoder.encode(rawPassword))
                .role(role).build());

        lierProfil(user, roleName, profilId);
        return user;
    }

    public User createUser(String username, String email, String rawPassword, String roleName) {
        return createUser(username, email, rawPassword, roleName, null);
    }

    // ── Modification ─────────────────────────────────────────────────────
    @Transactional
    public void updateUser(Long id, String username, String email,
                           String roleName, Long profilId) {
        User user = findById(id);

        // Vérifier unicité username (sauf si c'est le même utilisateur)
        userRepository.findByUsername(username)
            .filter(u -> !u.getId().equals(id))
            .ifPresent(u -> { throw new IllegalArgumentException(
                "Le nom d'utilisateur « " + username + " » est déjà utilisé."); });

        userRepository.findByEmail(email)
            .filter(u -> !u.getId().equals(id))
            .ifPresent(u -> { throw new IllegalArgumentException(
                "L'email « " + email + " » est déjà utilisé."); });

        var role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Rôle introuvable : " + roleName));

        user.setUsername(username);
        user.setEmail(email);
        user.setRole(role);
        userRepository.save(user);

        // Lier ou délier le profil
        lierProfil(user, roleName, profilId);
    }

    /** Rétrocompatibilité sans profilId */
    public void updateUser(Long id, String username, String email, String roleName) {
        updateUser(id, username, email, roleName, null);
    }

    // ── Lier un profil étudiant ou professeur ─────────────────────────────
    private void lierProfil(User user, String roleName, Long profilId) {
        if (profilId == null) return;

        if ("ETUDIANT".equals(roleName)) {
            etudiantRepository.findById(profilId).ifPresent(e -> {
                e.setUser(user);
                etudiantRepository.save(e);
            });
        } else if ("PROFESSEUR".equals(roleName)) {
            professeurRepository.findById(profilId).ifPresent(p -> {
                p.setUser(user);
                professeurRepository.save(p);
            });
        }
    }

    // ── Mot de passe ──────────────────────────────────────────────────────
    public boolean changePassword(Long userId, String ancienMdp, String nouveauMdp) {
        User user = findById(userId);
        if (!passwordEncoder.matches(ancienMdp, user.getPassword())) return false;
        user.setPassword(passwordEncoder.encode(nouveauMdp));
        userRepository.save(user);
        return true;
    }

    public void resetPassword(Long userId, String nouveauMdp) {
        User user = findById(userId);
        user.setPassword(passwordEncoder.encode(nouveauMdp));
        userRepository.save(user);
    }

    public void deleteById(Long id) { userRepository.deleteById(id); }
}
