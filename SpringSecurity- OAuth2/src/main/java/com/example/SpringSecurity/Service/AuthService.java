package com.example.SpringSecurity.Service;

import com.example.SpringSecurity.Dto.LoginRequest;
import com.example.SpringSecurity.Dto.LoginResponse;
import com.example.SpringSecurity.Dto.ProvidedType;
import com.example.SpringSecurity.Dto.SignUpRequestDto;
import com.example.SpringSecurity.Entities.User;
import com.example.SpringSecurity.Repositories.UserRepository;
import com.example.SpringSecurity.Security.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.security.AuthProvider;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {


    private final AuthenticationManager authenticationManager;


    private final UserService userDetailsService;

    private final AuthUtil authUtil;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;



    public String login(LoginRequest loginRequest) {

        // Here the authenicate will use userDetailsService and check from DB whether
        // the login details are correct are not.
       Authentication authentication = authenticationManager
               .authenticate(new UsernamePasswordAuthenticationToken(loginRequest.username(),loginRequest.password()));

       User user = (User) authentication.getPrincipal();

        String token = authUtil.generateAccessToken(user);
        return token;





    }

    public String signup(LoginRequest loginRequest) {
       User user = userRepository.findByUsername(loginRequest.username()).orElse(null);
       if(user!=null) throw new RuntimeException("User already exists");
       user = User.builder().username(loginRequest.username()).password(passwordEncoder.encode(loginRequest.password())).build();
       userRepository.save(user);
       return "User Created Successfully";
    }

    public ResponseEntity<LoginResponse> handleOAuth2LoginRequest(OAuth2User oAuth2User, String registrationId) {
        ProvidedType providerType = authUtil.getProviderType(registrationId);
        String providerId =  authUtil.getProviderId(oAuth2User,registrationId);

        User user = userRepository.findByProviderIdAndProviderType(providerId, providerType).orElse(null);
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");

        User emailUser = userRepository.findByUsername(email).orElse(null);

        if(user == null && emailUser == null) {
            // signup flow:
            String username = authUtil.determineUsernameFromOAuth2User(oAuth2User, registrationId, providerId);
            user = signUpInternal(new SignUpRequestDto(username, null, name), providerType, providerId);
        } else if(user != null) {
            if(email != null && !email.isBlank() && !email.equals(user.getUsername())) {
                user.setUsername(email);
                userRepository.save(user);
            }
        } else {
            throw new BadCredentialsException("This email is already registered with provider "+emailUser.getProviderType());
        }

        LoginResponse loginResponse = new LoginResponse(authUtil.generateAccessToken(user), HttpStatus.OK);
        return ResponseEntity.ok(loginResponse);

    }
    public User signUpInternal(SignUpRequestDto signupRequestDto, ProvidedType authProviderType, String providerId) {
        User user = userRepository.findByUsername(signupRequestDto.getUsername()).orElse(null);

        if(user != null) throw new IllegalArgumentException("User already exists");

        user = User.builder()
                .username(signupRequestDto.getUsername())
                .providerId(providerId)
                .providerType(authProviderType)
                .build();

        if(authProviderType == ProvidedType.EMAIL) {
            user.setPassword(passwordEncoder.encode(signupRequestDto.getPassword()));
        }

        user = userRepository.save(user);

        return user;
    }
}
