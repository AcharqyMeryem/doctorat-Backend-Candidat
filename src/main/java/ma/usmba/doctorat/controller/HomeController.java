package ma.usmba.doctorat.controller;

import ma.usmba.doctorat.model.AuthUser;
import ma.usmba.doctorat.repository.AuthUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HomeController {

    @Autowired
    private AuthUserRepository userRepository;

    @GetMapping({"/", "/home"})
    public String home() { return "home"; }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/hello")
    public String hello(Model model) {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        AuthUser user = null;
        if (principal instanceof AuthUser u) {
            user = u;
        } else if (principal instanceof OidcUser oidc) {
            user = userRepository.findByEmail(oidc.getEmail()).orElse(null);
        }

        model.addAttribute("username", user.getUsername());
        model.addAttribute("message", user.getMessage());
        return "hello";
    }

    @GetMapping("/candidat/test")
    @ResponseBody
    @PreAuthorize("hasRole('CANDIDAT')")
    public String testCandidat() { return "OK candidat"; }

    @GetMapping("/professeur/test")
    @ResponseBody
    @PreAuthorize("hasRole('PROFESSEUR')")
    public String testProfesseur() { return "OK professeur"; }
}