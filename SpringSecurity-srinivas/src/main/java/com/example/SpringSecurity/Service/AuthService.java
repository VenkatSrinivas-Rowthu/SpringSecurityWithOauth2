package com.example.SpringSecurity.Service;

import com.example.SpringSecurity.Dto.LoginRequest;
import com.example.SpringSecurity.Entities.User;
import com.example.SpringSecurity.Repositories.UserRepository;
import com.example.SpringSecurity.Security.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service

public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserService userDetailsService;
    @Autowired
    private AuthUtil authUtil;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;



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
}
