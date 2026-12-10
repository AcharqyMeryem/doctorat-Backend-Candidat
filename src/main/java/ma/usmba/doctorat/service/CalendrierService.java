package ma.usmba.doctorat.service;

import lombok.RequiredArgsConstructor;
import ma.usmba.doctorat.model.Calendrier;
import ma.usmba.doctorat.repository.CalendrierRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

/** Vérification des délais (table directeur_pole_calendrier). PARTAGÉ. */
@Service
@RequiredArgsConstructor
public class CalendrierService {

    /** Valeurs de la colonne "action". Le directeur de pôle les gère (P4). */
    public static final String PROPOSER_SUJET = "PROPOSER_SUJET"; // prof : ajouter / modifier / supprimer un sujet
    public static final String POSTULER = "POSTULER";             // candidat : choisir un sujet

    private final CalendrierRepository calendrierRepository;

    public boolean estOuvert(String action) {
        LocalDate today = LocalDate.now();
        return calendrierRepository.findByAction(action)
                .map(c -> isBetween(today, c))
                .orElse(false);
    }

    /** Lance 403 si la période est fermée. À appeler au début des actions limitées dans le temps. */
    public void verifierOuvert(String action) {
        if (!estOuvert(action)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Délai dépassé ou non ouvert : " + action);
        }
    }

    private boolean isBetween(LocalDate d, Calendrier c) {
        return c.getDateDebut() != null && c.getDateFin() != null
                && !d.isBefore(c.getDateDebut()) && !d.isAfter(c.getDateFin());
    }
}
