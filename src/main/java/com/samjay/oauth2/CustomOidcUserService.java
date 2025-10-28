package com.samjay.oauth2;

import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomOidcUserService extends OidcUserService {

    private final UserRepository userRepository;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {

        OidcUser oidcUser = super.loadUser(userRequest);

        String provider = userRequest.getClientRegistration().getRegistrationId();

        String providerId = oidcUser.getSubject();

        String email = oidcUser.getEmail();

        String name = oidcUser.getFullName();

        String avatar = oidcUser.getPicture();

        User user = userRepository
                .findByProviderAndProviderId(provider, providerId)
                .orElseGet(() -> User.builder()
                        .provider(provider)
                        .providerId(providerId)
                        .build());

        user.setEmail(email);

        user.setName(name);

        user.setAvatarUrl(avatar);

        userRepository.save(user);

        return oidcUser;
    }
}
