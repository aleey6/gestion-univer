package ma.dev.gestionuniversite.service;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.Professeur;
import ma.dev.gestionuniversite.entity.User;
import ma.dev.gestionuniversite.exception.DeleteNotAllowedException;
import ma.dev.gestionuniversite.exception.EntityNotFoundException;
import ma.dev.gestionuniversite.repository.ProfesseurRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProfesseurService {

    private final ProfesseurRepository professeurRepository;

    public List<Professeur> findAll() {
        return professeurRepository.findAll();
    }

    public Professeur findById(Long id) {
        return professeurRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Professeur introuvable : " + id));
    }

    public Professeur findByUser(User user) {
        return professeurRepository.findByUser(user)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun profil professeur lié à ce compte."));
    }

    public void save(Professeur professeur) {
        professeurRepository.save(professeur);
    }

    public void deleteById(Long id) {
        Professeur professeur = findById(id);

        // Protection : professeur avec des séances
        if (professeur.getSeances() != null && !professeur.getSeances().isEmpty()) {
            throw new DeleteNotAllowedException(
                "Impossible de supprimer le professeur « " +
                professeur.getNom() + " " + professeur.getPrenom() +
                " » : " + professeur.getSeances().size() + " séance(s) lui sont assignées.");
        }

        professeurRepository.deleteById(id);
    }
}
