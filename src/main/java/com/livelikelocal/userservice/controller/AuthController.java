package com.livelikelocal.userservice.controller;

import com.livelikelocal.userservice.dto.auth.*;
import com.livelikelocal.userservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * POST /api/auth/register - Inscription d'un nouvel utilisateur
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.ok(authService.register(req));
    }

    /**
     * POST /api/auth/login - Connexion d'un utilisateur
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    /**
     * POST /api/auth/forgot-password - Demande de réinitialisation de mot de passe
     * Envoie un email avec un lien de réinitialisation
     */
    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        authService.forgotPassword(req);
        return ResponseEntity.ok(MessageResponse.of(
                "Si un compte existe avec cet email, un lien de réinitialisation a été envoyé."
        ));
    }

    /**
     * POST /api/auth/reset-password - Réinitialisation du mot de passe avec un token
     */
    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        authService.resetPassword(req);
        return ResponseEntity.ok(MessageResponse.of("Mot de passe réinitialisé avec succès."));
    }

    /**
     * POST /api/auth/change-password - Changer le mot de passe (utilisateur connecté)
     * Nécessite une authentification
     */
    @PostMapping("/change-password")
    public ResponseEntity<MessageResponse> changePassword(
            Authentication auth,
            @Valid @RequestBody ChangePasswordRequest req) {
        UUID userId = UUID.fromString(auth.getName());
        authService.changePassword(userId, req);
        return ResponseEntity.ok(MessageResponse.of("Mot de passe modifié avec succès."));
    }

    /**
     * POST /api/auth/refresh-token - Rafraîchir le token JWT
     * Permet de renouveler un token expiré (dans les 7 jours suivant l'expiration)
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest req) {
        return ResponseEntity.ok(authService.refreshToken(req));
    }
}