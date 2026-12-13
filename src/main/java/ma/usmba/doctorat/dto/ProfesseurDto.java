package ma.usmba.doctorat.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProfesseurDto {
    private Long id;
    private String nom;
    private String prenom;
    private String grade;
}