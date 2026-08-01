package com.almerco.api_banco_lmz.service;

import com.almerco.api_banco_lmz.dto.auth.AuthRequest;
import com.almerco.api_banco_lmz.dto.auth.AuthResponse;

public interface AuthService {
    AuthResponse login(AuthRequest request);
}