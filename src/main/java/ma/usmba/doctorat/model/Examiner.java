package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "professeur_examiner")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Examiner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String decision;
    private float noteDossier;
    private int noteEntretien;
    private boolean publier;

    @ManyToOne
    private Commission commission;

    @ManyToOne
    private Sujet sujet;

    @ManyToOne
    private Candidat candidat;

    private boolean valider;
}