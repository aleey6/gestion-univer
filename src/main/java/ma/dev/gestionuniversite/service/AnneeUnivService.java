package ma.dev.gestionuniversite.service;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.AnneeUniv;
import ma.dev.gestionuniversite.exception.EntityNotFoundException;
import ma.dev.gestionuniversite.repository.AnneeUnivRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AnneeUnivService {

    private final AnneeUnivRepository anneeUnivRepository;

    public List<AnneeUniv> findAll() {
        return anneeUnivRepository.findAll();
    }

    public AnneeUniv findById(Long id) {
        return anneeUnivRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Année introuvable : " + id));
    }

    /**
     * Crée une année universitaire.
     * Vérifie l'unicité avant insertion pour retourner un message clair.
     */
    public AnneeUniv save(AnneeUniv anneeUniv) {
        // Si c'est une création (pas d'id) → vérifier doublon
        if (anneeUniv.getId() == null && anneeUnivRepository.existsByAnnee(anneeUniv.getAnnee())) {
            throw new IllegalArgumentException(
                "L'année universitaire « " + anneeUniv.getAnnee() + " » existe déjà.");
        }
        return anneeUnivRepository.save(anneeUniv);
    }

    public void deleteById(Long id) {
        anneeUnivRepository.deleteById(id);
    }

    public boolean anneeExists(String annee) {
        return anneeUnivRepository.existsByAnnee(annee);
    }
}
