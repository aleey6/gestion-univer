package ma.dev.gestionuniversite.service;

import lombok.RequiredArgsConstructor;
import ma.dev.gestionuniversite.entity.Type;
import ma.dev.gestionuniversite.repository.TypeRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeService {

    private final TypeRepository typeRepository;

    public List<Type> findAll() {
        return typeRepository.findAll();
    }

    public Type findById(Long id) {
        return typeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Type introuvable : " + id));
    }

    public void save(Type type) {
        typeRepository.save(type);
    }

    public void deleteById(Long id) {
        typeRepository.deleteById(id);
    }

    public boolean nomExists(String nom) {
        return typeRepository.existsByNom(nom);
    }
}
