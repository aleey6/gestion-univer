package ma.dev.gestionuniversite.service;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.Etudiant;
import ma.dev.gestionuniversite.entity.User;
import ma.dev.gestionuniversite.exception.DeleteNotAllowedException;
import ma.dev.gestionuniversite.exception.EntityNotFoundException;
import ma.dev.gestionuniversite.repository.EtudiantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EtudiantService {

    private final EtudiantRepository etudiantRepository;

    @Transactional(readOnly = true)
    public List<Etudiant> findAll() {
        return etudiantRepository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public Etudiant findById(Long id) {
        return etudiantRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new EntityNotFoundException("Étudiant introuvable : " + id));
    }

    public Etudiant findByUser(User user) {
        return etudiantRepository.findByUser(user)
                .orElseThrow(() -> new EntityNotFoundException("Aucun profil étudiant lié à ce compte."));
    }

    /** Étudiants de la filière associée au module — pour la saisie des notes */
    @Transactional(readOnly = true)
    public List<Etudiant> findByModuleFiliere(Long moduleId) {
        return etudiantRepository.findByModuleFiliereId(moduleId);
    }

    public void save(Etudiant etudiant) { etudiantRepository.save(etudiant); }

    public void deleteById(Long id) {
        Etudiant etudiant = etudiantRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Étudiant introuvable : " + id));
        if (etudiant.getAbsences() != null && !etudiant.getAbsences().isEmpty())
            throw new DeleteNotAllowedException("Impossible : " + etudiant.getAbsences().size() + " absence(s) enregistrée(s).");
        if (etudiant.getNotes() != null && !etudiant.getNotes().isEmpty())
            throw new DeleteNotAllowedException("Impossible : " + etudiant.getNotes().size() + " note(s) enregistrée(s).");
        etudiantRepository.deleteById(id);
    }

    public boolean cneExists(String cne) { return etudiantRepository.existsByCne(cne); }
}
