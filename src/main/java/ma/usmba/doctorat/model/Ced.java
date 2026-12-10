package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "professeur_ced")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Ced {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;
    private String pathImage;
    private String initiale;
    private String titre;

    @ManyToOne
    private Professeur directeur;
}