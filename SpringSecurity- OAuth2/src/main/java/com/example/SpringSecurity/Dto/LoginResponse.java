package com.example.SpringSecurity.Dto;

import org.springframework.http.HttpStatus;

public record LoginResponse(String jwtToken,HttpStatus status) {
}
