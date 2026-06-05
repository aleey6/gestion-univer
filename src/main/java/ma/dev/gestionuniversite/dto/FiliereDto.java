package ma.dev.gestionuniversite.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor
public class FiliereDto {
    private Long   id;
    private String nom;
    private long   nbModules;
    private long   nbEtudiants;
}
