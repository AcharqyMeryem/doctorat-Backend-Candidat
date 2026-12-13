package ma.usmba.doctorat.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SujetPageDto {
    private List<SujetDto> sujets;   // les sujets de cette page
    private int page;                // numéro de la page (commence à 0)
    private int totalPages;
    private long totalSujets;
}