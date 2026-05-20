package com.vladb.gamecore_app.security;

import com.vladb.gamecore_app.entity.User;
import com.vladb.gamecore_app.service.JwtService;
import com.vladb.gamecore_app.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2Handler implements AuthenticationSuccessHandler {
    private final UserService userService;
    private final JwtService jwtService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        System.out.println("OAuth2 attributes: " + oAuth2User.getAttributes());

        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name") != null
                ? oAuth2User.getAttribute("name")
                : oAuth2User.getAttribute("login");

        String avatar = oAuth2User.getAttribute("picture") != null
                ? oAuth2User.getAttribute("picture")
                : oAuth2User.getAttribute("avatar_url");

        if (email == null) {
            email = oAuth2User.getAttribute("login") + "@github.com";
        }

        if (name == null) {
            name = oAuth2User.getAttribute("login");
        }

        try {
            User user = userService.findOrCreateOAuth2User(email, name, avatar);
            String token = jwtService.generateJwtToken(user);
            response.sendRedirect("/?token=" + token);
        } catch (Exception e) {
            response.sendRedirect("/login?error=oauth2");
        }
    }
}
