package com.samjay.oauth2;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private static final Logger logger = LoggerFactory.getLogger(CustomOAuth2UserService.class);

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) {

        OAuth2User oAuth2User = super.loadUser(request);

        String provider = request.getClientRegistration().getRegistrationId();

        Object providerIdObj = oAuth2User.getAttribute("id");

        String providerId = providerIdObj != null ? String.valueOf(providerIdObj) : null;

        logger.debug("THIS IS THE PROVIDER ID {}", providerId);

        String email = oAuth2User.getAttribute("email");

        logger.debug("THIS IS THE EMAIL {}", email);

        String name = oAuth2User.getAttribute("name");

        logger.debug("THIS IS THE NAME {}", name);

        String avatar = oAuth2User.getAttribute("avatar_url");

        logger.debug("THIS IS THE PICTURE {}", avatar);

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

        return oAuth2User;
    }
}
