package com.example.astryx.controller;

import com.example.astryx.dto.LoginRequest;
import com.example.astryx.dto.RegisterRequest;
import com.example.astryx.entity.User;
import com.example.astryx.exception.EmailAlreadyExistsException;
import com.example.astryx.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@Tag(name = "Authentication", description = "Реєстрація, вхід та поточний користувач")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;

    public UserController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          AuthenticationManager authenticationManager,
                          SecurityContextRepository securityContextRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
    }

    @Operation(summary = "Реєстрація нового користувача")
    @ApiResponse(responseCode = "200", description = "Успішна реєстрація")
    @ApiResponse(responseCode = "400", description = "Невалідні дані або email вже існує")
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest body,
                                      HttpServletRequest request,
                                      HttpServletResponse response) {
        String email = body.getEmail().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            log.warn("Registration attempt with existing email: {}", email);
            throw new EmailAlreadyExistsException("Користувач з таким email вже існує");
        }

        User user = new User();
        user.setEmail(email);
        user.setFirstName(body.getFirstName().trim());
        user.setLastName(body.getLastName().trim());
        user.setPasswordHash(passwordEncoder.encode(body.getPassword()));
        userRepository.save(user);

        log.info("User registered: {}", email);
        authenticateAndSave(email, body.getPassword(), request, response);
        return ResponseEntity.ok(userDto(user));
    }

    @Operation(summary = "Вхід в систему")
    @ApiResponse(responseCode = "200", description = "Успішний вхід")
    @ApiResponse(responseCode = "401", description = "Невірний email або пароль")
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest body,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        String email = body.getEmail().trim().toLowerCase();
        try {
            authenticateAndSave(email, body.getPassword(), request, response);
        } catch (BadCredentialsException e) {
            log.warn("Failed login attempt for: {}", email);
            return ResponseEntity.status(401).body("Невірний email або пароль");
        }

        User user = userRepository.findByEmail(email).orElseThrow();
        log.info("User logged in: {}", email);
        return ResponseEntity.ok(userDto(user));
    }

    @Operation(summary = "Поточний авторизований користувач")
    @ApiResponse(responseCode = "200", description = "Дані користувача")
    @ApiResponse(responseCode = "401", description = "Не авторизовано")
    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body("Не авторизовано");
        }
        return userRepository.findByEmail(auth.getName())
            .map(u -> ResponseEntity.ok(userDto(u)))
            .orElse(ResponseEntity.status(401).build());
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        if (request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }
        return ResponseEntity.ok("Вихід успішний");
    }

    private void authenticateAndSave(String email, String password,
                                     HttpServletRequest req, HttpServletResponse res) {
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, password)
        );
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(auth);
        SecurityContextHolder.setContext(ctx);
        securityContextRepository.saveContext(ctx, req, res);
    }

    private Map<String, Object> userDto(User u) {
        Map<String, Object> m = new HashMap<>();
        m.put("id",        u.getId());
        m.put("email",     u.getEmail());
        m.put("firstName", u.getFirstName());
        m.put("lastName",  u.getLastName() != null ? u.getLastName() : "");
        m.put("role",      u.getRole());
        m.put("photoUrl",  u.getPhotoUrl() != null ? u.getPhotoUrl() : "");
        m.put("createdAt", u.getCreatedAt() != null ? u.getCreatedAt().toString() : "");
        return m;
    }
}
