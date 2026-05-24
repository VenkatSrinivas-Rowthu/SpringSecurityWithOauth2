package com.example.SpringSecurity.Security;

import com.example.SpringSecurity.Entities.User;
import com.example.SpringSecurity.Repositories.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    AuthUtil authUtil;

    @Autowired
    UserRepository userRepository;

    @Autowired
    @Qualifier("handlerExceptionResolver")
    HandlerExceptionResolver resolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
       try {
           String requestToken = request.getHeader("Authorization");

           if (requestToken == null || !requestToken.startsWith("Bearer")) {
               filterChain.doFilter(request, response);
               return;

           }

           String token = requestToken.split("Bearer ")[1];
           String username = authUtil.getUsername(token);
           if (username != null || SecurityContextHolder.getContext().getAuthentication() == null) {
               User user = userRepository.findByUsername(username).orElseThrow();
               UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                       new UsernamePasswordAuthenticationToken(username, null, null);
               SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
           }
           filterChain.doFilter(request, response);
       }catch (Exception e){
           resolver.resolveException(request,response,null,e);

       }






    }
}
