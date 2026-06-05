package ma.dev.gestionuniversite.service;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.dto.SeanceDto;
import ma.dev.gestionuniversite.entity.Seance;
import ma.dev.gestionuniversite.exception.DeleteNotAllowedException;
import ma.dev.gestionuniversite.exception.EntityNotFoundException;
import ma.dev.gestionuniversite.repository.SeanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeanceService {

    private final SeanceRepository seanceRepository;

    /** Admin : toutes les séances avec nbAbsences */
    @Transactional(readOnly = true)
    public List<SeanceDto> findAll() {
        return seanceRepository.findAllWithCounts();
    }

    /** Professeur : ses séances avec nbAbsences */
    @Transactional(readOnly = true)
    public List<SeanceDto> findByProfesseur(Long professeurId) {
        return seanceRepository.findByProfesseurIdWithCounts(professeurId);
    }

    public Seance findById(Long id) {
        return seanceRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new EntityNotFoundException("Séance introuvable : " + id));
    }

    public void save(Seance seance) {
        seanceRepository.save(seance);
    }

    public void deleteById(Long id) {
        Seance seance = seanceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Séance introuvable : " + id));
        if (seance.getAbsences() != null && !seance.getAbsences().isEmpty())
            throw new DeleteNotAllowedException(
                "Impossible de supprimer la séance du « " + seance.getDateSeance() +
                " » : " + seance.getAbsences().size() + " absence(s) enregistrée(s).");
        seanceRepository.deleteById(id);
    }
}
