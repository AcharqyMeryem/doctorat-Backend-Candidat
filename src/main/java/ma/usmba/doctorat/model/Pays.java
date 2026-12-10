package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "candidat_pays")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pays {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
}