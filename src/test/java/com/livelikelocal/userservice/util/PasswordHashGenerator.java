package com.livelikelocal.userservice.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "Tarajiyadawla@1919";
        String hash = encoder.encode(password);
        System.out.println("Hash BCrypt pour '" + password + "':");
        System.out.println(hash);
    }
}
