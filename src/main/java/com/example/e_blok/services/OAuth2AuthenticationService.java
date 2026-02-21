package com.example.e_blok.services;


import com.example.e_blok.models.dto.auth.AuthenticationResponse;

public interface OAuth2AuthenticationService {

    String getOAuthGoogleLoginUrl();

    AuthenticationResponse processOAuthGoogleLogin(String code);

    // НОВ МЕТОД: За Mobile & Modern Web
    AuthenticationResponse processGoogleIdToken(String idTokenString);
}
