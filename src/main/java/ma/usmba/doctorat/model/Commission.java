package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "professeur_commission")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Commission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate dateCommission;
    private String lieu;
    private LocalTime heure;

    @ManyToOne
    private Laboratoire labo;


    @ManyToMany
    @JoinTable(name = "professeur_commission_professeurs",
            joinColumns = @JoinColumn(name = "commission_id"),
            inverseJoinColumns = @JoinColumn(name = "professeur_id"))
    private List<Professeur> professeurs = new ArrayList<>();

    /** Sujets examinés par cette commission (attendu par le frontend). */
    @ManyToMany
    @JoinTable(name = "professeur_commission_sujets",
            joinColumns = @JoinColumn(name = "commission_id"),
            inverseJoinColumns = @JoinColumn(name = "sujet_id"))
    private List<Sujet> sujets = new ArrayList<>();

    /** Commission validée par le directeur de labo. */
    private boolean valider;
}