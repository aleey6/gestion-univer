package ma.dev.gestionuniversite.service;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.Absence;
import ma.dev.gestionuniversite.entity.Etudiant;
import ma.dev.gestionuniversite.entity.Seance;
import ma.dev.gestionuniversite.repository.AbsenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AbsenceService {

    private final AbsenceRepository absenceRepository;

    public List<Absence> findAll() { return absenceRepository.findAll(); }

    public Absence findById(Long id) {
        return absenceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Absence introuvable : " + id));
    }

    public void save(Absence absence) { absenceRepository.save(absence); }
    public void deleteById(Long id)   { absenceRepository.deleteById(id); }

    /**
     * Absences d'un étudiant avec toutes les relations chargées
     * → séance, cours, module, professeur bien remplis pour Svelte.
     */
    @Transactional(readOnly = true)
    public List<Absence> findByEtudiant(Long etudiantId) {
        return absenceRepository.findByEtudiantIdWithDetails(etudiantId);
    }

    public List<Absence> findBySeance(Long seanceId) {
        return absenceRepository.findBySeanceIdWithEtudiant(seanceId);
    }

    @Transactional
    public void marquerAbsences(Seance seance, List<Etudiant> etudiants) {
        List<Absence> existantes = absenceRepository.findBySeanceId(seance.getId());
        for (Etudiant etudiant : etudiants) {
            boolean dejaAbsent = existantes.stream()
                    .anyMatch(a -> a.getEtudiant().getId().equals(etudiant.getId()));
            if (!dejaAbsent) {
                absenceRepository.save(Absence.builder()
                        .date(seance.getDateSeance() != null ? seance.getDateSeance() : LocalDate.now())
                        .etudiant(etudiant)
                        .seance(seance)
                        .build());
            }
        }
    }
}
