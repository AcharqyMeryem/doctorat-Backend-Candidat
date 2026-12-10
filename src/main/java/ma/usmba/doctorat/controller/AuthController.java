package ma.usmba.doctorat.controller;

import lombok.RequiredArgsConstructor;
import ma.usmba.doctorat.dto.UserInfoDto;
import ma.usmba.doctorat.model.AuthGroup;
import ma.usmba.doctorat.model.AuthUser;
import ma.usmba.doctorat.security.CurrentUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {

    private final CurrentUserService currentUserService;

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
}
