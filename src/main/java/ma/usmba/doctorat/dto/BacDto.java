package ma.usmba.doctorat.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BacDto {
    private String serie;        // ex : Sciences Mathématiques A
    private Integer anneeBac;    // ex : 2018
    private String mention;
    private double moyenne;
    private String lycee;
    private String academie;
    private String ville;
    private String province;
    private String pays;
    private boolean releveDepose; // true si le relevé du bac est déjà envoyé
}