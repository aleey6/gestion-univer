package ma.dev.gestionuniversite.repository;

import ma.dev.gestionuniversite.entity.Professeur;
import ma.dev.gestionuniversite.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ProfesseurRepository extends JpaRepository<Professeur, Long> {
    Optional<Professeur> findByUser(User user);
}
