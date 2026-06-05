package ma.dev.gestionuniversite.repository;

import ma.dev.gestionuniversite.entity.Absence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AbsenceRepository extends JpaRepository<Absence, Long> {

    List<Absence> findByEtudiantId(Long etudiantId);
    List<Absence> findBySeanceId(Long seanceId);

    /**
     * Absences d'un étudiant avec séance → cours → module → professeur
     * en JOIN FETCH pour éviter les nulls côté Svelte.
     */
    @Query("SELECT a FROM Absence a " +
           "LEFT JOIN FETCH a.etudiant " +
           "LEFT JOIN FETCH a.seance s " +
           "LEFT JOIN FETCH s.cours c " +
           "LEFT JOIN FETCH c.module m " +
           "LEFT JOIN FETCH s.professeur " +
           "WHERE a.etudiant.id = :etudiantId " +
           "ORDER BY a.date DESC")
    List<Absence> findByEtudiantIdWithDetails(@Param("etudiantId") Long etudiantId);

    /**
     * Absences d'une séance avec données étudiant complètes.
     */
    @Query("SELECT a FROM Absence a " +
           "LEFT JOIN FETCH a.etudiant " +
           "WHERE a.seance.id = :seanceId")
    List<Absence> findBySeanceIdWithEtudiant(@Param("seanceId") Long seanceId);
}
