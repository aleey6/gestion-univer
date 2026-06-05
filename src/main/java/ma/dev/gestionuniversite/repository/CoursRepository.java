package ma.dev.gestionuniversite.repository;

import ma.dev.gestionuniversite.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CoursRepository extends JpaRepository<Cours, Long> {
    List<Cours> findByModuleId(Long moduleId);
    List<Cours> findByProfesseurId(Long professeurId);

    @Query("SELECT c FROM Cours c LEFT JOIN FETCH c.module m LEFT JOIN FETCH m.filiere WHERE c.professeur.id = :profId")
    List<Cours> findByProfesseurIdWithDetails(@Param("profId") Long profId);
}
