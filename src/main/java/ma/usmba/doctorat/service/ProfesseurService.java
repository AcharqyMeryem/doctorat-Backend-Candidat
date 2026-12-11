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
 * P1 (Boutayna) : PROFESSEUR (sujets, candidats de mes sujets, commissions, résultats, inscrits).
 * Toute la logique métier de cette partie est ici.
 * Le ApiController appelle seulement les méthodes de ce service.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ProfesseurService {

    private final CurrentUserService currentUserService;
    private final DtoMapper mapper;
    private final SujetRepository sujetRepository;
    private final CalendrierService calendrierService;

    /** EXEMPLE à suivre : les sujets du prof connecté (id récupéré depuis la session). */
    @Transactional(readOnly = true)
    public PageResult<SujetDto> mesSujets() {
        Professeur prof = currentUserService.getProfesseur();
        List<SujetDto> sujets = sujetRepository.findByProfesseur(prof).stream()
                .map(mapper::toDto)
                .toList();
        return PageResult.of(sujets);
    }

    // TODO P1 : creerSujet, modifierSujet (avant délai + mon sujet), supprimerSujet,
    //           mesCandidats, mesCommissions, mesResultats, mesInscrits
}
