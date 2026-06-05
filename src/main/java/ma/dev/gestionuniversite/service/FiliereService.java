package ma.dev.gestionuniversite.service;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.dto.FiliereDto;
import ma.dev.gestionuniversite.entity.Etudiant;
import ma.dev.gestionuniversite.entity.Filiere;
import ma.dev.gestionuniversite.exception.DeleteNotAllowedException;
import ma.dev.gestionuniversite.exception.EntityNotFoundException;
import ma.dev.gestionuniversite.repository.EtudiantRepository;
import ma.dev.gestionuniversite.repository.FiliereRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FiliereService {

    private final FiliereRepository  filiereRepository;
    private final EtudiantRepository etudiantRepository;

    /**
     * Liste des filières avec compteurs — retourne des DTOs.
     * Aucun @JsonIgnore problème : on ne sérialise pas l'entité Filiere directement.
     */
    @Transactional(readOnly = true)
    public List<FiliereDto> findAll() {
        return filiereRepository.findAllWithCounts();
    }

    /**
     * Détail d'une filière (pour la page edit — pas besoin des compteurs).
     */
    @Transactional(readOnly = true)
    public Filiere findById(Long id) {
        return filiereRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Filière introuvable : " + id));
    }

    /**
     * Étudiants d'une filière — requête directe sans passer par @JsonIgnore.
     */
    @Transactional(readOnly = true)
    public List<Etudiant> getEtudiants(Long filiereId) {
        return filiereRepository.findEtudiantsByFiliereId(filiereId);
    }

    public void save(Filiere filiere) {
        filiereRepository.save(filiere);
    }

    @Transactional
    public void addEtudiant(Long filiereId, Long etudiantId) {
        Filiere filiere = filiereRepository.findById(filiereId)
                .orElseThrow(() -> new EntityNotFoundException("Filière introuvable : " + filiereId));
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new EntityNotFoundException("Étudiant introuvable : " + etudiantId));
        etudiant.setFiliere(filiere);
        etudiantRepository.save(etudiant);
    }

    @Transactional
    public void removeEtudiant(Long etudiantId) {
        Etudiant etudiant = etudiantRepository.findById(etudiantId)
                .orElseThrow(() -> new EntityNotFoundException("Étudiant introuvable : " + etudiantId));
        etudiant.setFiliere(null);
        etudiantRepository.save(etudiant);
    }

    public void deleteById(Long id) {
        Filiere filiere = findById(id);

        long nbEtudiants = etudiantRepository.countByFiliereId(id);
        if (nbEtudiants > 0)
            throw new DeleteNotAllowedException(
                "Impossible de supprimer la filière « " + filiere.getNom() +
                " » : " + nbEtudiants + " étudiant(s) y sont inscrits.");

        filiereRepository.deleteById(id);
    }

    public boolean nomExists(String nom) {
        return filiereRepository.existsByNom(nom);
    }
}
