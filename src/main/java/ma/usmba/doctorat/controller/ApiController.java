package ma.usmba.doctorat.controller;

import lombok.RequiredArgsConstructor;
import ma.usmba.doctorat.dto.*;
import ma.usmba.doctorat.model.AuthGroup;
import ma.usmba.doctorat.model.AuthUser;
import ma.usmba.doctorat.security.CurrentUserService;
import ma.usmba.doctorat.service.AdminService;
import ma.usmba.doctorat.service.CandidatService;
import ma.usmba.doctorat.service.LaboService;
import ma.usmba.doctorat.service.ProfesseurService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * LE controller unique de l'application (demandé par le prof).
 *
 * Règles :
 *  - Chacun écrit SEULEMENT dans sa section.
 *  - 2-3 lignes max par méthode : toute la logique va dans le service de sa partie.
 *  - Faire "Git > Pull" avant chaque push.
 *
 * Les préfixes d'URL sont protégés par rôle dans WebSecurityConfig
 * (/api/professeur/** = PROFESSEUR, /api/candidat/** = CANDIDAT, etc.).
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final CurrentUserService currentUserService;
    private final ProfesseurService professeurService; // P1 Boutayna
    private final CandidatService candidatService;     // P2 Meryem
    private final LaboService laboService;             // P3 Nour el Houda
    private final AdminService adminService;           // P4 Hiba

    // =====================================================================
    // COMMUN : utilisateur connecté
    // =====================================================================

    /** Infos de l'utilisateur connecté + ses rôles ("candidat", "professeur", "directeur_labo"...). */
    @GetMapping("/get-user-info/")
    public UserInfoDto userInfo() {
        AuthUser u = currentUserService.getAuthUser();
        List<String> groups = u.getGroups().stream()
                .map(AuthGroup::getName)
                .map(String::toLowerCase)
                .toList();
        return new UserInfoDto(u.getLastName(), u.getFirstName(), u.getEmail(), null, groups, null);
    }

    // =====================================================================
    // P1 : PROFESSEUR  (/api/professeur/...)  →  ProfesseurService
    // =====================================================================

    /** EXEMPLE : les sujets du prof connecté. */
    @GetMapping("/professeur/sujets")
    public PageResult<SujetDto> mesSujets() {
        return professeurService.mesSujets();
    }

    // TODO P1 : POST /professeur/sujets, PUT /professeur/sujets/{id}, DELETE /professeur/sujets/{id},
    //           GET /professeur/candidats, /professeur/commissions, /professeur/resultats, /professeur/inscrits

    // =====================================================================
    // P2 : CANDIDAT  (/api/candidat/...)  →  CandidatService
    // =====================================================================

    // TODO P2 : GET/PUT /candidat/profil, CRUD /candidat/diplomes, /candidat/diplomes/{id}/annexes,
    //           GET /public/sujets, GET/POST/DELETE /candidat/postulations, GET /candidat/notifications

    // =====================================================================
    // P3 : DIRECTEUR DE LABO  (/api/labo/...)  →  LaboService
    // =====================================================================

    // TODO P3 : GET /labo/sujets, /labo/professeurs, /labo/candidats, CRUD /labo/commissions,
    //           POST /labo/commissions/{id}/convoquer, GET/PUT /labo/examiner, POST /labo/examiner/valider

    // =====================================================================
    // P4 : PÔLE / CED / SCOLARITÉ  (/api/pole, /api/ced, /api/scolarite)  →  AdminService
    // =====================================================================

    // TODO P4 : GET/PUT /pole/calendrier, POST /pole/publier-sujets, /pole/publier-liste-principale,
    //           /pole/publier-liste-attente, GET /ced/..., GET/POST /scolarite/inscriptions
}
