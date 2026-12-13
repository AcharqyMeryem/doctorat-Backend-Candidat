package ma.usmba.doctorat.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SujetDto {
    private Long id;
    private String titre;
    private String description;
    private String formationDoctorale;
    private boolean publier;
    private ProfesseurDto professeur;
    private ProfesseurDto coDirecteur;
}