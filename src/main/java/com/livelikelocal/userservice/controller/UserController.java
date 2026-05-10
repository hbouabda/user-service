package com.livelikelocal.userservice.controller;

import com.livelikelocal.userservice.domain.User;
import com.livelikelocal.userservice.dto.UserMeResponse;
import com.livelikelocal.userservice.dto.user.TravelerPreferencesDto;
import com.livelikelocal.userservice.dto.user.UpdateAvatarResponse;
import com.livelikelocal.userservice.dto.user.UpdateUserRequest;
import com.livelikelocal.userservice.dto.user.UserPublicResponse;
import com.livelikelocal.userservice.exception.NotFoundException;
import com.livelikelocal.userservice.mapper.UserMapper;
import com.livelikelocal.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    /**
     * GET /api/users/me - Récupérer le profil de l'utilisateur connecté
     */
    @GetMapping("/me")
    public UserMeResponse me(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        User user = userService.findById(userId)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable"));

        return userMapper.toUserMeResponse(user);
    }

    /**
     * PUT /api/users/me - Modifier le profil de l'utilisateur connecté
     */
    @PutMapping("/me")
    public UserMeResponse updateMe(Authentication auth, @Valid @RequestBody UpdateUserRequest request) {
        UUID userId = UUID.fromString(auth.getName());
        User updatedUser = userService.updateUser(userId, request);

        return userMapper.toUserMeResponse(updatedUser);
    }

    /**
     * PUT /api/users/me/avatar - Modifier l'avatar de l'utilisateur connecté
     */
    @PutMapping("/me/avatar")
    public UpdateAvatarResponse updateAvatar(Authentication auth, @RequestParam("file") MultipartFile file) {
        UUID userId = UUID.fromString(auth.getName());

        // TODO: Implémenter le service de stockage de fichiers (S3, Cloudinary, etc.)
        // Pour l'instant, on simule avec une URL générée
        String avatarUrl = "/uploads/avatars/" + userId + "_" + file.getOriginalFilename();

        userService.updateAvatar(userId, avatarUrl);

        return UpdateAvatarResponse.builder()
                .avatarUrl(avatarUrl)
                .message("Avatar mis à jour avec succès")
                .build();
    }

    /**
     * GET /api/users/{id} - Récupérer le profil public d'un utilisateur
     */
    @GetMapping("/{id}")
    public UserPublicResponse getUserById(@PathVariable("id") UUID id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new NotFoundException("Utilisateur introuvable"));

        return userMapper.toUserPublicResponse(user);
    }

    /**
     * DELETE /api/users/me - Supprimer le compte de l'utilisateur connecté
     */
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMe(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        userService.deleteUser(userId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me/preferences")
    public TravelerPreferencesDto getTravelerPreferences(Authentication auth) {
        UUID userId = UUID.fromString(auth.getName());
        return userService.getTravelerPreferences(userId);
    }

    @PutMapping("/me/preferences")
    public UserMeResponse updateTravelerPreferences(Authentication auth,
                                                    @RequestBody TravelerPreferencesDto preferences) {
        UUID userId = UUID.fromString(auth.getName());
        userService.updateTravelerPreferences(userId, preferences);
        return userService.getUserProfileWithPreferences(userId);
    }
}