package ma.usmba.doctorat.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SujetCreationDto {
    private String titre;
    private String description;
    private Long formationDoctoraleId;
}