package com.grocery.inventory.service;

import com.grocery.inventory.dto.AuthResponse;
import com.grocery.inventory.dto.LoginRequest;
import com.grocery.inventory.dto.RegisterRequest;
import com.grocery.inventory.dto.UserResponse;
import com.grocery.inventory.exception.ConflictException;
import com.grocery.inventory.model.Role;
import com.grocery.inventory.model.User;
import com.grocery.inventory.repository.UserRepository;
import com.grocery.inventory.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String registrationCode;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       @Value("${app.registration-code:}") String registrationCode) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.registrationCode = registrationCode == null ? "" : registrationCode.trim();
    }

    /**
     * The very first account ever created becomes ADMIN; everyone after that is a MEMBER.
     * Admins can promote others later via PUT /api/users/{id}/role.
     */
    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (!registrationCode.isEmpty() && !registrationCode.equals(req.registrationCode() == null
                ? "" : req.registrationCode().trim())) {
            throw new AccessDeniedException("Invalid registration code");
        }

        String email = normalizeEmail(req.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email is already registered");
        }

        User user = new User();
        user.setName(req.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setRole(userRepository.count() == 0 ? Role.ADMIN : Role.MEMBER);
        user = userRepository.save(user);

        return new AuthResponse(jwtService.generateToken(user), UserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(normalizeEmail(req.email()))
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        return new AuthResponse(jwtService.generateToken(user), UserResponse.from(user));
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
