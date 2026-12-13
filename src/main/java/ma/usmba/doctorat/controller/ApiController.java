package ma.usmba.doctorat.controller;

import ma.usmba.doctorat.dto.SujetDto;
import ma.usmba.doctorat.dto.UserInfoDto;
import ma.usmba.doctorat.model.AuthGroup;
import ma.usmba.doctorat.model.AuthUser;
import ma.usmba.doctorat.security.CurrentUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Le controller unique de l'application.
 * Chacune écrit seulement dans sa section.
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private CurrentUserService currentUserService;

    // ========== COMMUN : utilisateur connecté ==========

    @GetMapping("/get-user-info/")
    public UserInfoDto userInfo() {
        AuthUser u = currentUserService.getAuthUser();
        List<String> groups = u.getGroups()
                .stream()
                .map(AuthGroup::getName)
                .collect(Collectors.toList());
        return new UserInfoDto(u.getLastName(), u.getFirstName(), u.getEmail(), groups);
    }

    // ========== P1 Boutayna : PROFESSEUR ==========

    // ========== P2 Meryem : CANDIDAT ==========

    // ========== P3 Nour el Houda : DIRECTEUR DE LABO ==========

    // ========== P4 Hiba : POLE / CED / SCOLARITE ==========
}