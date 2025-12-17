package com.DK_Soft.Stock_management.service;

import com.DK_Soft.Stock_management.dto.AuthenticationRequest;
import com.DK_Soft.Stock_management.dto.AuthenticationResponse;
import com.DK_Soft.Stock_management.dto.RegistrationRequest;
import com.DK_Soft.Stock_management.entity.Role;
import com.DK_Soft.Stock_management.entity.Token;
import com.DK_Soft.Stock_management.entity.User;
import com.DK_Soft.Stock_management.repository.RoleRepository;
import com.DK_Soft.Stock_management.repository.TokenRepository;
import com.DK_Soft.Stock_management.repository.UserRepository;
import com.DK_Soft.Stock_management.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public void register(RegistrationRequest request) {
        var userRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Le rôle ADMIN n'a pas été initialisé"));

        var user = User.builder()
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .accountLocked(false)
                .enabled(true)
                .role(userRole)
                .build();

        userRepository.save(user);
    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        var claims = new HashMap<String, Object>();
        var user = ((User) auth.getPrincipal());
        claims.put("fullName", user.getFullName());

        var jwtToken = jwtService.generateToken(claims, user);

        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

    private void saveUserToken(User user, String jwtToken) {
        var token = Token.builder()
                .user(user)
                .token(jwtToken)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .build();
        tokenRepository.save(token);
    }
}
