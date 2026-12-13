package ma.usmba.doctorat.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoDto {
    private String nom;
    private String prenom;
    private String email;
    private List<String> groups;
}