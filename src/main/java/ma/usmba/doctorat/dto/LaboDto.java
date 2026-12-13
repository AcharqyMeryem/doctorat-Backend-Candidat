package ma.usmba.doctorat.dto;

import lombok.*;

/** Un laboratoire pour la liste déroulante du filtre (sans les infos du directeur). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LaboDto {
    private Long id;
    private String nomLaboratoire;
    private String initial;
}