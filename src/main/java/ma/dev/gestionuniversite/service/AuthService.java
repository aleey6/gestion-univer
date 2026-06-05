package ma.dev.gestionuniversite.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.User;
import ma.dev.gestionuniversite.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * Authentifie l'utilisateur manuellement :
     *  1. findByUsername
     *  2. BCrypt.matches(rawPassword, hashedPassword)
     *  3. Stocke l'utilisateur en session
     *
     * @return true si login OK, false sinon
     */
    public boolean login(String username, String rawPassword, HttpSession session) {
        Optional<User> optUser = userRepository.findByUsername(username);

        if (optUser.isEmpty()) {
            return false;
        }

        User user = optUser.get();

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            return false;
        }

        // Stockage en session
        session.setAttribute("connectedUser", user);
        session.setAttribute("userRole", user.getRole().getName());
        return true;
    }

    /**
     * Déconnexion : invalide la session
     */
    public void logout(HttpSession session) {
        session.invalidate();
    }

    /**
     * Récupère l'utilisateur connecté depuis la session
     */
    public User getConnectedUser(HttpSession session) {
        return (User) session.getAttribute("connectedUser");
    }

    /**
     * Vérifie si un utilisateur est connecté
     */
    public boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("connectedUser") != null;
    }

    /**
     * Vérifie si l'utilisateur connecté a le rôle attendu
     */
    public boolean hasRole(HttpSession session, String roleName) {
        String role = (String) session.getAttribute("userRole");
        return roleName.equals(role);
    }
}
