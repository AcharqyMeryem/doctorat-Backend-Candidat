package ma.usmba.doctorat.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DiplomeDto {
    private Long id;
    private String intitule;        // ex : DUT Génie Informatique, Licence Fondamentale...
    private String type;            // DIPLOME, LICENCE ou MASTER (rempli par le service)
    private LocalDate dateCommission;
    private String mention;
    private String pays;
    private String etablissement;   // l'université
    private String specialite;      // la filière
    private String ville;
    private String province;
    private double moyenGenerale;
    private boolean releveDepose;   // true si le relevé de notes est déjà envoyé
}