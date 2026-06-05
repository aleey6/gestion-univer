package ma.dev.gestionuniversite.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "descriptions_seance")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DescriptionSeance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String contenu;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seance_id")
    private Seance seance;
}
