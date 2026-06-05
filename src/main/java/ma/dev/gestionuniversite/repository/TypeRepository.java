package ma.dev.gestionuniversite.repository;

import ma.dev.gestionuniversite.entity.Type;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TypeRepository extends JpaRepository<Type, Long> {
    Optional<Type> findByNom(String nom);
    boolean existsByNom(String nom);
}
