package com.hospital.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public record LoginRequest(String email, String password, boolean remember) {}

    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final SecurityContextRepository contextRepository;
    private final String dummyHash;

    public AuthController(JdbcTemplate jdbc, PasswordEncoder encoder,
                          SecurityContextRepository contextRepository) {
        this.jdbc = jdbc;
        this.encoder = encoder;
        this.contextRepository = contextRepository;
        this.dummyHash = encoder.encode("not-a-real-password");
    }

    private static Map<String, Object> body(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest req,
                                                     HttpServletRequest request,
                                                     HttpServletResponse response) {
        String email = req.email() == null ? "" : req.email().trim().toLowerCase();
        String password = req.password() == null ? "" : req.password();
        if (email.isEmpty() || password.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(body("success", false, "message", "Email and password are required."));
        }

        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT password_hash, full_name, role FROM app_users WHERE email = ?", email);
        boolean ok;
        if (rows.isEmpty()) {
            encoder.matches(password, dummyHash);
            ok = false;
        } else {
            ok = encoder.matches(password, (String) rows.get(0).get("password_hash"));
        }
        if (!ok) {
            return ResponseEntity.status(401)
                    .body(body("success", false, "message", "Incorrect email or password."));
        }

        Map<String, Object> user = rows.get(0);
        String role = String.valueOf(user.get("role"));
        if (request.getSession(false) != null) request.changeSessionId();

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(
                email, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
        SecurityContextHolder.setContext(context);
        contextRepository.saveContext(context, request, response);
        request.getSession(true).setMaxInactiveInterval(req.remember() ? 7 * 24 * 3600 : 2 * 3600);

        return ResponseEntity.ok(body("success", true,
                "data", body("email", email, "name", user.get("full_name"), "role", role)));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(Authentication auth) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT full_name, role FROM app_users WHERE email = ?", auth.getName());
        if (rows.isEmpty()) {
            return ResponseEntity.status(401).body(body("success", false, "message", "Not authenticated"));
        }
        return ResponseEntity.ok(body("success", true, "data",
                body("email", auth.getName(), "name", rows.get(0).get("full_name"),
                        "role", rows.get(0).get("role"))));
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        SecurityContextHolder.clearContext();
        return body("success", true);
    }
}
