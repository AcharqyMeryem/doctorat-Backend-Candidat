package ma.usmba.doctorat.dto;

import lombok.*;
import java.time.LocalDate;

/** L'inscription du candidat dans le sujet qu'il a choisi. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InscriptionDto {
    private Long id;
    private SujetDto sujet;
    private LocalDate dateDepot;
    private boolean valider;    // true quand la scolarité a validé
    private String remarque;    // commentaire de la scolarité
}
