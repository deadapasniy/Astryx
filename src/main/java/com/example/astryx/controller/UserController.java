package com.example.astryx.controller;

import com.example.astryx.entity.User;
import com.example.astryx.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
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

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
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

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body,
                                      HttpServletRequest request,
                                      HttpServletResponse response) {
        String email     = body.get("email");
        String password  = body.get("password");
        String firstName = body.get("firstName");
        String lastName  = body.get("lastName");

        if (isBlank(email) || isBlank(password) || isBlank(firstName) || isBlank(lastName)) {
            return ResponseEntity.badRequest().body("Всі поля обов'язкові");
        }
        if (password.length() < 6) {
            return ResponseEntity.badRequest().body("Пароль має бути не менше 6 символів");
        }
        if (userRepository.findByEmail(email.trim().toLowerCase()).isPresent()) {
            return ResponseEntity.badRequest().body("Користувач з таким email вже існує");
        }

        User user = new User();
        user.setEmail(email.trim().toLowerCase());
        user.setFirstName(firstName.trim());
        user.setLastName(lastName.trim());
        user.setPasswordHash(passwordEncoder.encode(password));
        userRepository.save(user);

        authenticateAndSave(user.getEmail(), password, request, response);
        return ResponseEntity.ok(userDto(user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {
        String email    = body.get("email");
        String password = body.get("password");

        if (isBlank(email) || isBlank(password)) {
            return ResponseEntity.badRequest().body("Email та пароль обов'язкові");
        }

        try {
            authenticateAndSave(email.trim().toLowerCase(), password, request, response);
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body("Невірний email або пароль");
        }

        User user = userRepository.findByEmail(email.trim().toLowerCase()).orElseThrow();
        return ResponseEntity.ok(userDto(user));
    }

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

    private boolean isBlank(String s) { return s == null || s.isBlank(); }
}
