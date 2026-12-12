package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "professeur_formationdoctorale")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormationDoctorale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String pathImage;
    private String initiale;
    private String titre;
    private String axeDeRecherche;
    private LocalDate dateAccreditation;

    @ManyToOne
    private Ced ced;

    @ManyToOne
    @JoinColumn(name = "etablissement_id")
    private Etablissement etablissement;
}