package ma.usmba.doctorat.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidatRegisterDto {
    private String nom;
    private String prenom;
    private String email;
    private String password;
}