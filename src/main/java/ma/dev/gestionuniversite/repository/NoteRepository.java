package ma.dev.gestionuniversite.repository;

import ma.dev.gestionuniversite.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    List<Note> findByModuleId(Long moduleId);
    List<Note> findByEtudiantId(Long etudiantId);
    Optional<Note> findByEtudiantIdAndModuleId(Long etudiantId, Long moduleId);

    /** Notes d'un module avec données étudiant complètes */
    @Query("SELECT n FROM Note n " +
           "LEFT JOIN FETCH n.etudiant " +
           "LEFT JOIN FETCH n.module " +
           "WHERE n.module.id = :moduleId " +
           "ORDER BY n.etudiant.nom, n.etudiant.prenom")
    List<Note> findByModuleIdWithEtudiant(@Param("moduleId") Long moduleId);

    /** Notes d'un étudiant avec données module complètes */
    @Query("SELECT n FROM Note n " +
           "LEFT JOIN FETCH n.module m " +
           "LEFT JOIN FETCH m.professeur " +
           "WHERE n.etudiant.id = :etudiantId " +
           "ORDER BY m.nom")
    List<Note> findByEtudiantIdWithModule(@Param("etudiantId") Long etudiantId);
}
