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
 * P3 (Nour el Houda) : DIRECTEUR DE LABO (commissions : min 3 profs + 1 externe, notes dossier/orale, PV).
 * Toute la logique métier de cette partie est ici.
 * Le ApiController appelle seulement les méthodes de ce service.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class LaboService {

    private final CurrentUserService currentUserService;
    private final DtoMapper mapper;
    // TODO P3 : sujetsDuLabo, professeursDuLabo, candidatsDuLabo,
    //           commissions (CRUD + règles), convoquer, saisirNotes (Examiner), validerPV
}
