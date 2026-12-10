package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "candidat_annexe")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Annexe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String typeAnnexe;

    private String titre;

    private String pathFile;

    @ManyToOne
    private Diplome diplome;
}