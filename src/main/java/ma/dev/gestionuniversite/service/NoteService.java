package ma.dev.gestionuniversite.service;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.Note;
import ma.dev.gestionuniversite.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;

    public List<Note> findAll() { return noteRepository.findAll(); }

    public Note findById(Long id) {
        return noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note introuvable : " + id));
    }

    public List<Note> findByModule(Long moduleId) {
        return noteRepository.findByModuleId(moduleId);
    }

    /** Charge les notes avec les données étudiant complètes */
    public List<Note> findByModuleWithEtudiants(Long moduleId) {
        return noteRepository.findByModuleIdWithEtudiant(moduleId);
    }

    public List<Note> findByEtudiant(Long etudiantId) {
        return noteRepository.findByEtudiantIdWithModule(etudiantId);
    }

    public void save(Note note) { noteRepository.save(note); }

    /**
     * Crée ou met à jour une note.
     * Si une note existe déjà pour cet étudiant + module → on la met à jour.
     */
    @Transactional
    public void saveOrUpdate(Note note) {
        if (note.getEtudiant() != null && note.getModule() != null) {
            noteRepository.findByEtudiantIdAndModuleId(
                    note.getEtudiant().getId(), note.getModule().getId())
                .ifPresent(existing -> note.setId(existing.getId()));
        }
        noteRepository.save(note);
    }

    public void deleteById(Long id) { noteRepository.deleteById(id); }
}
