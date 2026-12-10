package ma.usmba.doctorat.security;

import lombok.RequiredArgsConstructor;
import ma.usmba.doctorat.model.*;
import ma.usmba.doctorat.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Service PARTAGÉ : récupère l'utilisateur connecté depuis la session.
 * Ne jamais accepter l'id du prof / candidat depuis le frontend : utilisez ce service.
 */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final AuthUserRepository authUserRepository;
    private final ProfesseurRepository professeurRepository;
    private final CandidatRepository candidatRepository;
    private final LaboratoireRepository laboratoireRepository;
    private final CedRepository cedRepository;

    /** L'utilisateur connecté (login formulaire ou Google). 401 si non connecté. */
    public AuthUser getAuthUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non connecté");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof AuthUser u) {
            return authUserRepository.findById(u.getId()).orElseThrow(this::unauthorized);
        }
        if (principal instanceof OidcUser oidc) {
            return authUserRepository.findByEmail(oidc.getEmail()).orElseThrow(this::unauthorized);
        }
        return authUserRepository.findByUsername(auth.getName()).orElseThrow(this::unauthorized);
    }

    /** Le professeur connecté. 403 si l'utilisateur n'est pas professeur. */
    public Professeur getProfesseur() {
        return professeurRepository.findByUserId(getAuthUser().getId())
                .orElseThrow(() -> forbidden("Vous n'êtes pas professeur"));
    }

    /** Le candidat connecté. 403 si l'utilisateur n'est pas candidat. */
    public Candidat getCandidat() {
        return candidatRepository.findByUser(getAuthUser())
                .orElseThrow(() -> forbidden("Vous n'êtes pas candidat"));
    }

    /** Le laboratoire dirigé par le prof connecté (directeur de labo). */
    public Laboratoire getLaboDirige() {
        return laboratoireRepository.findByDirecteur(getProfesseur())
                .orElseThrow(() -> forbidden("Vous n'êtes pas directeur de laboratoire"));
    }

    /** Le CED dirigé par le prof connecté (directeur CED). */
    public Ced getCedDirige() {
        return cedRepository.findByDirecteur(getProfesseur())
                .orElseThrow(() -> forbidden("Vous n'êtes pas directeur de CED"));
    }

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utilisateur introuvable");
    }

    private ResponseStatusException forbidden(String msg) {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, msg);
    }
}
