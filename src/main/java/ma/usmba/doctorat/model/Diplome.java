package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "candidat_diplome")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Diplome {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String intitule;
    private String type;
    private LocalDate dateCommission;
    private String mention;
    private String pays;
    private String etablissement;
    private String specialite;
    private String ville;
    private String province;

    @Column(name = "moyen_generale")
    private double moyenGenerale;

    @ManyToOne
    private Candidat candidat;
}