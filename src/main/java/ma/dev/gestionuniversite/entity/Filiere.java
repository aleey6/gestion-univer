package ma.dev.gestionuniversite.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Entity
@Table(name = "filieres")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Filiere {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom de la filière est obligatoire")
    @Size(min = 2, max = 100)
    @Column(nullable = false, unique = true)
    private String nom;

    @JsonIgnore
    @OneToMany(mappedBy = "filiere", cascade = CascadeType.ALL)
    private List<ModuleEntity> modules;

    @JsonIgnore
    @OneToMany(mappedBy = "filiere")
    private List<Etudiant> etudiants;
}
