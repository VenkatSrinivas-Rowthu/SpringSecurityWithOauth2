package com.example.SpringSecurity.Security;

import com.example.SpringSecurity.Dto.LoginResponse;
import com.example.SpringSecurity.Service.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component

public class OAuthSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    @Lazy
    AuthService authService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {

        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
         OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
         String registrationId = token.getAuthorizedClientRegistrationId();
         ResponseEntity<LoginResponse> loginResponseResponse= authService.handleOAuth2LoginRequest(oAuth2User,registrationId);

         response.setStatus(loginResponseResponse.getStatusCode().value());
        response.getWriter().write(loginResponseResponse.getBody().jwtToken());
    }
}
