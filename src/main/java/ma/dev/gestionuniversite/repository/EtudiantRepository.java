package ma.dev.gestionuniversite.repository;

import ma.dev.gestionuniversite.entity.Etudiant;
import ma.dev.gestionuniversite.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    Optional<Etudiant> findByCne(String cne);
    boolean existsByCne(String cne);
    Optional<Etudiant> findByUser(User user);

    @Query("SELECT e FROM Etudiant e LEFT JOIN FETCH e.filiere LEFT JOIN FETCH e.anneeUniv ORDER BY e.nom, e.prenom")
    List<Etudiant> findAllWithDetails();

    @Query("SELECT e FROM Etudiant e LEFT JOIN FETCH e.filiere LEFT JOIN FETCH e.anneeUniv WHERE e.id = :id")
    Optional<Etudiant> findByIdWithDetails(@Param("id") Long id);

    /** Étudiants inscrits dans la filière d'un module — pour la saisie de notes */
    @Query("SELECT e FROM Etudiant e LEFT JOIN FETCH e.filiere f WHERE f.id = " +
           "(SELECT m.filiere.id FROM ModuleEntity m WHERE m.id = :moduleId) ORDER BY e.nom")
    List<Etudiant> findByModuleFiliereId(@Param("moduleId") Long moduleId);

    long countByFiliereId(Long filiereId);
}
