package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "professeur_etablissement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Etablissement {

    @Id
    private String idEtablissement;

    private String nomEtablissement;
}