package ma.usmba.doctorat.dto;

/** Corps reçu pour créer / modifier un sujet. Le professeur vient de la session, pas d'ici. */
public record SujetRequest(String titre, String description, Long formationDoctoraleId, Long coDirecteurId) {
}
