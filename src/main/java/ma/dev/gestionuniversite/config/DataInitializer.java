package ma.dev.gestionuniversite.config;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.*;
import ma.dev.gestionuniversite.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository        roleRepository;
    private final UserRepository        userRepository;
    private final ProfesseurRepository  professeurRepository;
    private final EtudiantRepository    etudiantRepository;
    private final FiliereRepository     filiereRepository;
    private final AnneeUnivRepository   anneeUnivRepository;
    private final TypeRepository        typeRepository;
    private final ModuleRepository      moduleRepository;
    private final CoursRepository       coursRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {

        // ── 1. Rôles ──────────────────────────────────────────────────────
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> roleRepository.save(
                        Role.builder().name("ADMIN").build()));
        Role profRole = roleRepository.findByName("PROFESSEUR")
                .orElseGet(() -> roleRepository.save(
                        Role.builder().name("PROFESSEUR").build()));
        Role etudiantRole = roleRepository.findByName("ETUDIANT")
                .orElseGet(() -> roleRepository.save(
                        Role.builder().name("ETUDIANT").build()));

        // ── 2. Types de séance ────────────────────────────────────────────
        typeRepository.findByNom("CM")
                .orElseGet(() -> typeRepository.save(Type.builder().nom("CM").build()));
        typeRepository.findByNom("TD")
                .orElseGet(() -> typeRepository.save(Type.builder().nom("TD").build()));
        typeRepository.findByNom("TP")
                .orElseGet(() -> typeRepository.save(Type.builder().nom("TP").build()));
        System.out.println(">>> [SEED] Types séance : CM, TD, TP");

        // ── 3. Compte ADMIN ───────────────────────────────────────────────
        if (userRepository.findByUsername("admin").isEmpty()) {
            userRepository.save(User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@universite.ma")
                    .role(adminRole).build());
            System.out.println(">>> [SEED] Admin      : admin / admin123");
        }

        // ── 4. Filière + Année de test ────────────────────────────────────
        Filiere filiere = filiereRepository.findByNom("Génie Informatique")
                .orElseGet(() -> filiereRepository.save(
                        Filiere.builder().nom("Génie Informatique").build()));

        AnneeUniv annee = anneeUnivRepository.findByAnnee("2024-2025")
                .orElseGet(() -> anneeUnivRepository.save(
                        AnneeUniv.builder().annee("2024-2025").build()));

        // ── 5. Compte PROFESSEUR + profil ─────────────────────────────────
        // ⚠️ On cherche par username via userRepository (évite LazyInit sur User)
        Professeur professeur;
        if (userRepository.findByUsername("prof1").isEmpty()) {
            User userProf = userRepository.save(User.builder()
                    .username("prof1")
                    .password(passwordEncoder.encode("prof123"))
                    .email("prof1@universite.ma")
                    .role(profRole).build());
            professeur = professeurRepository.save(Professeur.builder()
                    .nom("Alami").prenom("Mohammed").specialite("Informatique")
                    .user(userProf).build());
            System.out.println(">>> [SEED] Professeur : prof1 / prof123");
        } else {
            // Récupération via User (pas de stream sur Professeur → évite LazyInit)
            User userProf = userRepository.findByUsername("prof1").get();
            professeur = professeurRepository.findByUser(userProf).orElse(null);
        }

        // ── 6. Module + Cours de test ─────────────────────────────────────
        ModuleEntity module = moduleRepository.findAll().stream()
                .filter(m -> m.getNom().equals("Algorithmique"))
                .findFirst()
                .orElseGet(() -> moduleRepository.save(
                        ModuleEntity.builder()
                                .nom("Algorithmique")
                                .filiere(filiere)
                                .professeur(professeur)
                                .build()));

        if (coursRepository.findByModuleId(module.getId()).isEmpty()) {
            coursRepository.save(Cours.builder()
                    .titre("Introduction à l'algorithmique")
                    .module(module).build());
            coursRepository.save(Cours.builder()
                    .titre("Structures de données")
                    .module(module).build());
            coursRepository.save(Cours.builder()
                    .titre("Tri et recherche")
                    .module(module).build());
            System.out.println(">>> [SEED] Cours : 3 cours créés pour Algorithmique");
        }

        // ── 7. Compte ETUDIANT + profil ───────────────────────────────────
        if (userRepository.findByUsername("etudiant1").isEmpty()) {
            User userEtudiant = userRepository.save(User.builder()
                    .username("etudiant1")
                    .password(passwordEncoder.encode("etudiant123"))
                    .email("etudiant1@universite.ma")
                    .role(etudiantRole).build());
            etudiantRepository.save(Etudiant.builder()
                    .nom("Benali").prenom("Youssef").cne("G140001234")
                    .filiere(filiere).anneeUniv(annee)
                    .user(userEtudiant).build());
            System.out.println(">>> [SEED] Étudiant   : etudiant1 / etudiant123");
        }
    }
}
