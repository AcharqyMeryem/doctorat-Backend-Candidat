package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "candidat_postuler")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Postuler {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String pathFile;

    @ManyToOne
    private Candidat candidat;

    @ManyToOne
    private Sujet sujet;
}