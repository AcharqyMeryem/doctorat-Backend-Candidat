package ma.usmba.doctorat.dto;

import lombok.*;

/** Un résultat publié : le sujet + la décision de la commission. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResultatDto {
    private Long id;
    private SujetDto sujet;
    private String decision;   // "Liste principale", "Liste d'attente"...
}
