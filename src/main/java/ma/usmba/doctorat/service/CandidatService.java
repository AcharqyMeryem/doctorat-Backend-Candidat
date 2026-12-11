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
 * P2 (Meryem) : CANDIDAT (profil / CV, diplômes, annexes, postuler, notifications).
 * Toute la logique métier de cette partie est ici.
 * Le ApiController appelle seulement les méthodes de ce service.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CandidatService {

    private final CurrentUserService currentUserService;
    private final DtoMapper mapper;
    // TODO P2 : getProfil, modifierProfil, diplomes (CRUD), annexes,
    //           sujetsPublies, mesPostulations, postuler (délai POSTULER), annulerPostulation, notifications
}
