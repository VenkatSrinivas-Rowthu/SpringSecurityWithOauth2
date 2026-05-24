package com.example.SpringSecurity.Repositories;

import com.example.SpringSecurity.Dto.ProvidedType;
import com.example.SpringSecurity.Entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<User,Integer> {
    Optional<User> findByUsername(String username);

    Optional<User> findByProviderIdAndProviderType(String providerId, ProvidedType providerType);
}
