package ma.usmba.doctorat.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "auth_permission")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(name = "content_type_id")
    private Integer contentTypeId;

    private String codename;
}