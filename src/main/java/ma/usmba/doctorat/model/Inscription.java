package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "professeur_inscription")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Inscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dateDiposeDossier;
    private String remarque;
    private boolean valider;

    @ManyToOne
    private Candidat candidat;

    @ManyToOne
    private Sujet sujet;
}