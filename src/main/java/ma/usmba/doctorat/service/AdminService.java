package ma.usmba.doctorat.service;

import lombok.RequiredArgsConstructor;
import ma.usmba.doctorat.dto.*;
import ma.usmba.doctorat.model.*;
import ma.usmba.doctorat.repository.*;
import ma.usmba.doctorat.security.CurrentUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * P4 (Hiba) : PÔLE / CED / SCOLARITÉ (calendrier, publication des sujets et résultats, inscriptions).
 * Toute la logique métier de cette partie est ici.
 * Le ApiController appelle seulement les méthodes de ce service.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {

    private final CurrentUserService currentUserService;
    private final DtoMapper mapper;
    // TODO P4 : calendrier (lire / modifier), publierSujets, publierListePrincipale, publierListeAttente,
    //           vues CED (sujets, candidats, commissions, résultats), inscriptions scolarité
}
