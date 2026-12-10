package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "directeur_pole_calendrier")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Calendrier {

    @Id
    private Integer id;

    private String action;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String pour;
}