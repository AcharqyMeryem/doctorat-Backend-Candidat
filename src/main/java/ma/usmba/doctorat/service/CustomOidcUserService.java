package ma.usmba.doctorat.service;

import lombok.RequiredArgsConstructor;
import ma.usmba.doctorat.model.AuthUser;
import ma.usmba.doctorat.repository.AuthUserRepository;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {

    private final AuthUserRepository userRepository;

    @Override
    public OidcUser loadUser(OidcUserRequest request) throws OAuth2AuthenticationException {
        OidcUser oidc = super.loadUser(request);

        AuthUser user = userRepository.findByEmail(oidc.getEmail())
                .filter(AuthUser::isEnabled)
                .orElseThrow(() -> new OAuth2AuthenticationException(
                        new OAuth2Error("user_not_found", "Compte non autorisé", null)));

        return new DefaultOidcUser(user.getAuthorities(), oidc.getIdToken(), oidc.getUserInfo());
    }
}