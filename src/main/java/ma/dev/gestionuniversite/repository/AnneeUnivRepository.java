package ma.dev.gestionuniversite.repository;

import ma.dev.gestionuniversite.entity.AnneeUniv;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AnneeUnivRepository extends JpaRepository<AnneeUniv, Long> {
    boolean existsByAnnee(String annee);
    Optional<AnneeUniv> findByAnnee(String annee);
}
