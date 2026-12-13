package ma.usmba.doctorat.dto;

import lombok.*;

/** Un fichier lu sur le disque (CV, photo, relevé) + son type (pdf, image). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FichierDto {
    private byte[] contenu;
    private String type;   // ex : application/pdf, image/png, image/jpeg
}
