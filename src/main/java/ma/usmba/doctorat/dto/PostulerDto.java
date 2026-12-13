package ma.usmba.doctorat.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PostulerDto {
    private Long id;
    private SujetDto sujet;
}