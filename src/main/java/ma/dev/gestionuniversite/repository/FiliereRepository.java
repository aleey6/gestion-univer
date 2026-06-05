package ma.dev.gestionuniversite.repository;

import ma.dev.gestionuniversite.dto.FiliereDto;
import ma.dev.gestionuniversite.entity.Etudiant;
import ma.dev.gestionuniversite.entity.Filiere;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FiliereRepository extends JpaRepository<Filiere, Long> {

    boolean existsByNom(String nom);
    Optional<Filiere> findByNom(String nom);

    /**
     * Retourne les filières avec leur nombre de modules et étudiants
     * directement en SQL → évite @JsonIgnore et MultipleBagFetchException.
     */
    @Query("SELECT new ma.dev.gestionuniversite.dto.FiliereDto(" +
           "  f.id, f.nom," +
           "  (SELECT COUNT(m) FROM ModuleEntity m WHERE m.filiere = f)," +
           "  (SELECT COUNT(e) FROM Etudiant e WHERE e.filiere = f)" +
           ") FROM Filiere f ORDER BY f.nom")
    List<FiliereDto> findAllWithCounts();

    /**
     * Charge une filière avec ses modules (pour la page détail).
     */
    @Query("SELECT f FROM Filiere f LEFT JOIN FETCH f.modules WHERE f.id = :id")
    Optional<Filiere> findByIdWithDetails(@Param("id") Long id);

    /**
     * Charge uniquement les étudiants d'une filière (requête séparée).
     */
    @Query("SELECT f FROM Filiere f LEFT JOIN FETCH f.etudiants WHERE f.id = :id")
    Optional<Filiere> findByIdWithEtudiants(@Param("id") Long id);

    /**
     * Étudiants d'une filière retournés directement (pas via Filiere.etudiants).
     */
    @Query("SELECT e FROM Etudiant e WHERE e.filiere.id = :filiereId ORDER BY e.nom, e.prenom")
    List<Etudiant> findEtudiantsByFiliereId(@Param("filiereId") Long filiereId);
}
