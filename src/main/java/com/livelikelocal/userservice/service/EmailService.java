package com.livelikelocal.userservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service d'envoi d'emails.
 *
 * Note: Cette implémentation log les emails pour le développement.
 * Pour la production, intégrer un service SMTP (JavaMail, SendGrid, Mailgun, etc.)
 */
@Service
@Slf4j
public class EmailService {

    @Value("${app.frontend-url:http://localhost:4200}")
    private String frontendUrl;

    @Value("${app.email.from:noreply@livelikelocal.com}")
    private String fromEmail;

    /**
     * Envoie un email de réinitialisation de mot de passe.
     *
     * @param toEmail   Email du destinataire
     * @param firstName Prénom de l'utilisateur
     * @param token     Token de réinitialisation
     */
    public void sendPasswordResetEmail(String toEmail, String firstName, String token) {
        String resetLink = frontendUrl + "/reset-password?token=" + token;

        String subject = "livelikelocal - Réinitialisation de votre mot de passe";
        String body = buildPasswordResetEmailBody(firstName, resetLink);

        // TODO: Remplacer par l'envoi réel d'email (SMTP, SendGrid, etc.)
        log.info("=== EMAIL DE RÉINITIALISATION ===");
        log.info("De: {}", fromEmail);
        log.info("À: {}", toEmail);
        log.info("Sujet: {}", subject);
        log.info("Lien de réinitialisation: {}", resetLink);
        log.info("Token: {}", token);
        log.info("================================");
    }

    private String buildPasswordResetEmailBody(String firstName, String resetLink) {
        return String.format("""
            Bonjour %s,

            Vous avez demandé la réinitialisation de votre mot de passe livelikelocal.

            Cliquez sur le lien suivant pour définir un nouveau mot de passe :
            %s

            Ce lien est valable pendant 1 heure.

            Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.

            L'équipe livelikelocal
            """, firstName, resetLink);
    }

    /**
     * Envoie un email de confirmation de changement de mot de passe.
     *
     * @param toEmail   Email du destinataire
     * @param firstName Prénom de l'utilisateur
     */
    public void sendPasswordChangedEmail(String toEmail, String firstName) {
        String subject = "livelikelocal - Mot de passe modifié";

        // TODO: Remplacer par l'envoi réel d'email
        log.info("=== EMAIL DE CONFIRMATION ===");
        log.info("De: {}", fromEmail);
        log.info("À: {}", toEmail);
        log.info("Sujet: {}", subject);
        log.info("Message: Votre mot de passe a été modifié avec succès.");
        log.info("=============================");
    }
}