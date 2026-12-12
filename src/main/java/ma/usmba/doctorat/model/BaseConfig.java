package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "base_config")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BaseConfig {

    @Id
    private String id;

    @Column(name = "max_sujet_postuler")
    private int maxSujetPostuler;
}