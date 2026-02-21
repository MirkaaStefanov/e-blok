package com.example.e_blok.services;


import com.example.e_blok.models.dto.auth.AuthenticationRequest;
import com.example.e_blok.models.dto.auth.AuthenticationResponse;
import com.example.e_blok.models.dto.auth.PublicUserDTO;
import com.example.e_blok.models.dto.auth.RegisterRequest;
import com.example.e_blok.models.entity.User;

import java.io.IOException;

public interface AuthenticationService {
    AuthenticationResponse register(RegisterRequest request);

    AuthenticationResponse authenticate(AuthenticationRequest request);

    AuthenticationResponse refreshToken(String refreshToken) throws IOException;

    PublicUserDTO me(
            String jwtToken
    );

    void resetPassword(String token, String newPassword);

    void confirmRegistration(String verificationToken);

    User forgotPassword(String email);
}
