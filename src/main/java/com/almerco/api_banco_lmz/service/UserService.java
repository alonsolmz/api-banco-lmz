package com.almerco.api_banco_lmz.service;

import com.almerco.api_banco_lmz.dto.request.RegisterRequest;
import com.almerco.api_banco_lmz.dto.response.UserResponse;

public interface UserService {

    UserResponse registerUser(RegisterRequest request);

    UserResponse getUserById(Long id);
}
