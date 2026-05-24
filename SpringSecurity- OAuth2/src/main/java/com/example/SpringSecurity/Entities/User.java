package com.example.SpringSecurity.Entities;

import com.example.SpringSecurity.Dto.ProvidedType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.service.annotation.GetExchange;

import java.util.Collection;
import java.util.List;

@Entity
@Setter
@Getter
@NoArgsConstructor
@Builder
@AllArgsConstructor
@Table(name = "app_users")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer Id;
    @JoinColumn(unique = true,nullable = false)
    private String username;
    private String password;
    @Enumerated(EnumType.STRING)
    private ProvidedType providerType;
    private String providerId;
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }
}
