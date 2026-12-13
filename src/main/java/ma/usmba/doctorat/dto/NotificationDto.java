package ma.usmba.doctorat.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private Long id;
    private String type;
    private String sujetTitre;
    private LocalDate dateCommission;
    private String lieu;
    private LocalTime heure;
}