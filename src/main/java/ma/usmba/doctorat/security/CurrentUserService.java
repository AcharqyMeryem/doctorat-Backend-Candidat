package ma.usmba.doctorat.security;

import ma.usmba.doctorat.model.*;
import ma.usmba.doctorat.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

/**
 * Récupère l'utilisateur connecté depuis la session.
 * Ne jamais recevoir l'id du prof / candidat depuis le frontend.
 */
@Service
public class CurrentUserService {

    @Autowired
    private AuthUserRepository authUserRepository;
    @Autowired
    private ProfesseurRepository professeurRepository;
    @Autowired
    private CandidatRepository candidatRepository;
    @Autowired
    private LaboratoireRepository laboratoireRepository;
    @Autowired
    private CedRepository cedRepository;

    /** L'utilisateur connecté (login formulaire ou Google). */
    public AuthUser getAuthUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new RuntimeException("Non connecté");
        }
        if (auth.getPrincipal() instanceof OidcUser oidc) {
            return authUserRepository.findByEmail(oidc.getEmail())
                    .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
        }
        return authUserRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable"));
    }

    /** Le professeur connecté. */
    public Professeur getProfesseur() {
        return professeurRepository.findByUserId(getAuthUser().getId())
                .orElseThrow(() -> new RuntimeException("Vous n'êtes pas professeur"));
    }

    /** Le candidat connecté. */
    public Candidat getCandidat() {
        return candidatRepository.findByUser(getAuthUser())
                .orElseThrow(() -> new RuntimeException("Vous n'êtes pas candidat"));
    }

    /** Le laboratoire dirigé par le prof connecté. */
    public Laboratoire getLaboDirige() {
        return laboratoireRepository.findByDirecteur(getProfesseur())
                .orElseThrow(() -> new RuntimeException("Vous n'êtes pas directeur de laboratoire"));
    }

    /** Le CED dirigé par le prof connecté. */
    public Ced getCedDirige() {
        return cedRepository.findByDirecteur(getProfesseur())
                .orElseThrow(() -> new RuntimeException("Vous n'êtes pas directeur de CED"));
    }
}