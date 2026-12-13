package ma.usmba.doctorat.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class CandidatDto {
    // Infos du compte (table auth_user)
    private String nom;
    private String prenom;
    private String email;

    // Infos personnelles (table candidat_candidat)
    private String cne;
    private String cin;
    private String nomCandidatAr;
    private String prenomCandidatAr;
    private String adresse;
    private String adresseAr;
    private String sexe;
    private String villeDeNaissance;
    private String villeDeNaissanceAr;
    private String ville;
    private LocalDate dateDeNaissance;
    private String typeDeHandiCape;
    private String telCandidat;
    private String situationFamiliale;
    private Long paysId;
    private boolean fonctionaire;

    // CV et photo : envoyés à part (upload). Ici on dit seulement s'ils existent.
    private boolean cvDepose;
    private boolean photoDeposee;
}