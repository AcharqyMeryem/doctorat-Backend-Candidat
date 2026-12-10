package ma.usmba.doctorat.dto;

import ma.usmba.doctorat.model.FormationDoctorale;

public record SujetDto(Long id, ProfesseurDto professeur, ProfesseurDto coDirecteur,
                       String titre, String description,
                       FormationDoctorale formationDoctorale, boolean publier) {
}
