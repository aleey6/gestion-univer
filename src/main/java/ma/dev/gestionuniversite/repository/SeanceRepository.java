package ma.dev.gestionuniversite.repository;

import ma.dev.gestionuniversite.dto.SeanceDto;
import ma.dev.gestionuniversite.entity.Seance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeanceRepository extends JpaRepository<Seance, Long> {

    List<Seance> findByProfesseurId(Long professeurId);

    /**
     * Séances d'un professeur avec le compteur d'absences calculé en SQL.
     * Évite le @JsonIgnore sur Seance.absences.
     */
    @Query("SELECT new ma.dev.gestionuniversite.dto.SeanceDto(" +
           "  s.id, s.dateSeance, s.cours, s.professeur, s.type," +
           "  (SELECT COUNT(a) FROM Absence a WHERE a.seance = s)" +
           ") FROM Seance s " +
           "WHERE s.professeur.id = :profId " +
           "ORDER BY s.dateSeance DESC")
    List<SeanceDto> findByProfesseurIdWithCounts(@Param("profId") Long profId);

    /**
     * Toutes les séances avec compteur (admin).
     */
    @Query("SELECT new ma.dev.gestionuniversite.dto.SeanceDto(" +
           "  s.id, s.dateSeance, s.cours, s.professeur, s.type," +
           "  (SELECT COUNT(a) FROM Absence a WHERE a.seance = s)" +
           ") FROM Seance s " +
           "ORDER BY s.dateSeance DESC")
    List<SeanceDto> findAllWithCounts();

    @Query("SELECT s FROM Seance s " +
           "LEFT JOIN FETCH s.cours c " +
           "LEFT JOIN FETCH c.module m " +
           "LEFT JOIN FETCH m.filiere " +
           "LEFT JOIN FETCH s.professeur " +
           "LEFT JOIN FETCH s.type " +
           "WHERE s.id = :id")
    Optional<Seance> findByIdWithDetails(@Param("id") Long id);
}
