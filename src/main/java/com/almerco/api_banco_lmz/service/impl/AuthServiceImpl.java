package com.almerco.api_banco_lmz.service.impl;

import com.almerco.api_banco_lmz.dto.auth.AuthRequest;
import com.almerco.api_banco_lmz.dto.auth.AuthResponse;
import com.almerco.api_banco_lmz.security.jwt.JwtUtils;
import com.almerco.api_banco_lmz.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @Override
    public AuthResponse login(AuthRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String jwt = jwtUtils.generarToken(authentication.getName());

        return AuthResponse.builder()
                .token(jwt)
                .type("Bearer")
                .email(request.getEmail())
                .build();
    }
}
