package com.livelikelocal.userservice.service;

import com.livelikelocal.userservice.domain.GuideProfile;
import com.livelikelocal.userservice.domain.PasswordResetToken;
import com.livelikelocal.userservice.domain.Role;
import com.livelikelocal.userservice.domain.User;
import com.livelikelocal.userservice.dto.auth.*;
import com.livelikelocal.userservice.exception.BadRequestException;
import com.livelikelocal.userservice.exception.NotFoundException;
import com.livelikelocal.userservice.exception.UnauthorizedException;
import com.livelikelocal.userservice.mapper.UserMapper;
import com.livelikelocal.userservice.repository.GuideProfileRepository;
import com.livelikelocal.userservice.repository.PasswordResetTokenRepository;
import com.livelikelocal.userservice.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final GuideProfileRepository guideProfileRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final EmailService emailService;

    @Value("${security.jwt.hmac-secret}")
    private String secret;
    @Value("${security.jwt.issuer}")
    private String issuer;
    @Value("${security.jwt.access-token-minutes}")
    private int accessTokenMinutes;
    @Value("${security.jwt.refresh-exp-days:7}")
    private int refreshTokenDays;

    private static final int PASSWORD_RESET_TOKEN_HOURS = 1;

    public AuthService(UserRepository userRepository,
                       GuideProfileRepository guideProfileRepository,
                       PasswordResetTokenRepository passwordResetTokenRepository,
                       PasswordEncoder passwordEncoder,
                       UserMapper userMapper,
                       EmailService emailService) {
        this.userRepository = userRepository;
        this.guideProfileRepository = guideProfileRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.emailService = emailService;
    }

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail().toLowerCase())) {
            throw new BadRequestException("Email déjà utilisé");
        }

        User u = userMapper.toEntity(req, passwordEncoder.encode(req.getPassword()));
        u.setCreatedAt(LocalDateTime.now());
        u = userRepository.save(u);

        // Si c'est un guide, créer un profil minimal
        if (req.getRole() == Role.AMATEUR_GUIDE || req.getRole() == Role.PRO_GUIDE) {
            GuideProfile gp = new GuideProfile();
            gp.setUser(u);
            gp.setGuideType(req.getRole() == Role.PRO_GUIDE ? "PRO" : "AMATEUR");
            gp.setVerified(false);
            gp.setCertified(req.getRole() == Role.PRO_GUIDE);
            guideProfileRepository.save(gp);
        }

        return new AuthResponse(generateAccessToken(u));
    }

    public AuthResponse login(LoginRequest req) {
        User u = userRepository.findByEmail(req.getEmail().toLowerCase())
                .orElseThrow(() -> new UnauthorizedException("Identifiants invalides"));

        if (!passwordEncoder.matches(req.getPassword(), u.getPasswordHash())) {
            throw new UnauthorizedException("Identifiants invalides");
        }

        return new AuthResponse(generateAccessToken(u));
    }

    /**
     * Demande de réinitialisation de mot de passe.
     * Génère un token et envoie un email.
     */
    @Transactional
    public void forgotPassword(ForgotPasswordRequest req) {
        User user = userRepository.findByEmail(req.getEmail().toLowerCase())
                .orElse(null);

        // Pour des raisons de sécurité, on retourne toujours succès
        // même si l'email n'existe pas (évite l'énumération des emails)
        if (user == null) {
            log.info("Tentative de reset pour email inexistant: {}", req.getEmail());
            return;
        }

        // Vérifier s'il existe déjà un token valide (évite le spam)
        if (passwordResetTokenRepository.existsByUserAndUsedAtIsNullAndExpiresAtAfter(user, LocalDateTime.now())) {
            log.info("Token de reset déjà existant pour: {}", req.getEmail());
            // On ne renvoie pas d'erreur pour éviter l'énumération
            return;
        }

        // Supprimer les anciens tokens de cet utilisateur
        passwordResetTokenRepository.deleteByUser(user);

        // Générer un nouveau token
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiresAt(LocalDateTime.now().plusHours(PASSWORD_RESET_TOKEN_HOURS))
                .build();

        passwordResetTokenRepository.save(resetToken);

        // Envoyer l'email
        emailService.sendPasswordResetEmail(user.getEmail(), user.getFirstName(), token);

        log.info("Token de reset généré pour: {}", user.getEmail());
    }

    /**
     * Réinitialisation du mot de passe avec un token.
     */
    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByTokenAndUsedAtIsNull(req.getToken())
                .orElseThrow(() -> new BadRequestException("Token invalide ou déjà utilisé"));

        if (resetToken.isExpired()) {
            throw new BadRequestException("Token expiré. Veuillez faire une nouvelle demande.");
        }

        User user = resetToken.getUser();

        // Mettre à jour le mot de passe
        user.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);

        // Marquer le token comme utilisé
        resetToken.setUsedAt(LocalDateTime.now());
        passwordResetTokenRepository.save(resetToken);

        // Envoyer email de confirmation
        emailService.sendPasswordChangedEmail(user.getEmail(), user.getFirstName());

        log.info("Mot de passe réinitialisé pour: {}", user.getEmail());
    }

    /**
     * Changement de mot de passe (utilisateur connecté).
     */
    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Utilisateur non trouvé"));

        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Mot de passe actuel incorrect");
        }

        // Vérifier que le nouveau mot de passe est différent
        if (passwordEncoder.matches(req.getNewPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Le nouveau mot de passe doit être différent de l'ancien");
        }

        // Mettre à jour le mot de passe
        user.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);

        // Envoyer email de confirmation
        emailService.sendPasswordChangedEmail(user.getEmail(), user.getFirstName());

        log.info("Mot de passe changé pour userId: {}", userId);
    }

    /**
     * Rafraîchissement du token JWT.
     * Vérifie le token actuel (même expiré) et génère un nouveau.
     */
    public AuthResponse refreshToken(RefreshTokenRequest req) {
        try {
            byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
            var key = Keys.hmacShaKeyFor(keyBytes);

            Claims claims;
            try {
                claims = Jwts.parserBuilder()
                        .setSigningKey(key)
                        .build()
                        .parseClaimsJws(req.getToken())
                        .getBody();
            } catch (ExpiredJwtException e) {
                // Le token est expiré mais la signature est valide
                claims = e.getClaims();

                // Vérifier que le token n'est pas trop vieux (max 7 jours après expiration)
                Date expiration = claims.getExpiration();
                Instant maxRefreshTime = expiration.toInstant().plus(refreshTokenDays, ChronoUnit.DAYS);
                if (Instant.now().isAfter(maxRefreshTime)) {
                    throw new UnauthorizedException("Token trop ancien, veuillez vous reconnecter");
                }
            }

            // Récupérer l'utilisateur
            UUID userId = UUID.fromString(claims.getSubject());
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new UnauthorizedException("Utilisateur non trouvé"));

            // Générer un nouveau token
            return new AuthResponse(generateAccessToken(user));

        } catch (UnauthorizedException e) {
            throw e;
        } catch (Exception e) {
            log.error("Erreur lors du refresh token", e);
            throw new UnauthorizedException("Token invalide");
        }
    }

    private String generateAccessToken(User u) {
        Instant now = Instant.now();
        Instant exp = now.plus(accessTokenMinutes, ChronoUnit.MINUTES);

        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        var key = Keys.hmacShaKeyFor(keyBytes);

        return Jwts.builder()
                .setIssuer(issuer)
                .setSubject(String.valueOf(u.getUserId()))
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .claim("email", u.getEmail())
                .claim("role", u.getRole().name())
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}