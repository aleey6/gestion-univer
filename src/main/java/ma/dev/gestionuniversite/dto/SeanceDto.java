package ma.dev.gestionuniversite.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.dev.gestionuniversite.entity.Cours;
import ma.dev.gestionuniversite.entity.Professeur;
import ma.dev.gestionuniversite.entity.Type;

import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class SeanceDto {
    private Long       id;
    private LocalDate  dateSeance;
    private Cours      cours;
    private Professeur professeur;
    private Type       type;
    private long       nbAbsences;
}
