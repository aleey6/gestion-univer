package ma.dev.gestionuniversite.service;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.ModuleEntity;
import ma.dev.gestionuniversite.exception.DeleteNotAllowedException;
import ma.dev.gestionuniversite.exception.EntityNotFoundException;
import ma.dev.gestionuniversite.repository.ModuleRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ModuleService {

    private final ModuleRepository moduleRepository;

    public List<ModuleEntity> findAll() {
        return moduleRepository.findAll();
    }

    public ModuleEntity findById(Long id) {
        return moduleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Module introuvable : " + id));
    }

    public void save(ModuleEntity module) {
        moduleRepository.save(module);
    }

    public void deleteById(Long id) {
        ModuleEntity module = findById(id);

        // Protection : module avec des cours
        if (module.getCours() != null && !module.getCours().isEmpty()) {
            throw new DeleteNotAllowedException(
                "Impossible de supprimer le module « " + module.getNom() +
                " » : " + module.getCours().size() + " cours y sont rattachés.");
        }

        // Protection : module avec des notes
        if (module.getNotes() != null && !module.getNotes().isEmpty()) {
            throw new DeleteNotAllowedException(
                "Impossible de supprimer le module « " + module.getNom() +
                " » : " + module.getNotes().size() + " note(s) y sont enregistrées.");
        }

        moduleRepository.deleteById(id);
    }
}
