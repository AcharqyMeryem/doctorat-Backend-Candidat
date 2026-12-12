package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "professeur_laboratoire")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Laboratoire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomLaboratoire;
    private String description;
    private String pathImage;
    private String initial;

    @ManyToOne
    private Ced ced;

    @ManyToOne
    private Professeur directeur;

    @ManyToOne
    @JoinColumn(name = "etablissement_id")
    private Etablissement etablissement;
}