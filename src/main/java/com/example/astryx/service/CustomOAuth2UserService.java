package com.example.astryx.service;

import com.example.astryx.entity.User;
import com.example.astryx.repository.UserRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2UserAuthority;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    public CustomOAuth2UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User oauthUser = super.loadUser(request);
        Map<String, Object> attrs = oauthUser.getAttributes();

        String googleId  = (String) attrs.get("sub");
        String email     = (String) attrs.get("email");
        String firstName = (String) attrs.getOrDefault("given_name", "");
        String lastName  = (String) attrs.getOrDefault("family_name", "");
        String photo     = (String) attrs.get("picture");

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User u = new User();
            u.setEmail(email);
            u.setFirstName(firstName.isBlank() ? email.split("@")[0] : firstName);
            u.setLastName(lastName);
            u.setRole("USER");
            return u;
        });

        user.setGoogleId(googleId);
        user.setPhotoUrl(photo);
        if (user.getFirstName() == null || user.getFirstName().isBlank()) {
            user.setFirstName(firstName.isBlank() ? email.split("@")[0] : firstName);
        }
        userRepository.save(user);

        var authority = new OAuth2UserAuthority("ROLE_" + user.getRole(), attrs);
        return new DefaultOAuth2User(List.of(authority), attrs, "email");
    }
}
