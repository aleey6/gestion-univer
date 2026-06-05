package ma.dev.gestionuniversite.service;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.Cours;
import ma.dev.gestionuniversite.exception.DeleteNotAllowedException;
import ma.dev.gestionuniversite.exception.EntityNotFoundException;
import ma.dev.gestionuniversite.repository.CoursRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CoursService {

    private final CoursRepository coursRepository;

    public List<Cours> findAll() {
        return coursRepository.findAll();
    }

    public Cours findById(Long id) {
        return coursRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cours introuvable : " + id));
    }

    public List<Cours> findByModule(Long moduleId) {
        return coursRepository.findByModuleId(moduleId);
    }

    /** Cours du professeur connecté avec détails module+filière */
    public List<Cours> findByProfesseur(Long professeurId) {
        return coursRepository.findByProfesseurIdWithDetails(professeurId);
    }

    public void save(Cours cours) {
        coursRepository.save(cours);
    }

    public void deleteById(Long id) {
        Cours cours = findById(id);
        if (cours.getSeances() != null && !cours.getSeances().isEmpty()) {
            throw new DeleteNotAllowedException(
                "Impossible de supprimer le cours « " + cours.getTitre() +
                " » : " + cours.getSeances().size() + " séance(s) y sont rattachées.");
        }
        coursRepository.deleteById(id);
    }
}
