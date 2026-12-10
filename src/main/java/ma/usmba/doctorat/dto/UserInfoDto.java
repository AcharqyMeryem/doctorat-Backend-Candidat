package ma.usmba.doctorat.dto;

import java.util.List;

/** Réponse de /api/get-user-info/ (même format que le modèle UserInfo du frontend). */
public record UserInfoDto(String nom, String prenom, String email, String pathPhoto,
                          List<String> groups, Object misc) {
}
