package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "professeur_sujet")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Sujet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String description;
    private boolean publier;

    @ManyToOne
    private Professeur coDirecteur;

    @ManyToOne
    private FormationDoctorale formationDoctorale;

    @ManyToOne
    private Professeur professeur;
}