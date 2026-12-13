package ma.usmba.doctorat.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ParcoursDto {
    private DiplomeDto diplome;
    private DiplomeDto licence;
    private DiplomeDto master;
}