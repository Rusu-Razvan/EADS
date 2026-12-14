package org.example.vehicle_routing_optimization_system.identity.internal.web;

import org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.security.JwtUtils;
import org.example.vehicle_routing_optimization_system.identity.internal.application.AuthService;
import org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.persistence.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthenticationManager authenticationManager;
    private final AuthService authService;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    public AuthController(AuthenticationManager authenticationManager, AuthService authService,
                          JwtUtils jwtUtils, UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.authService = authService;
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
    }

    @PostMapping({"/register", "/api/auth/register"})
    public ResponseEntity<?> registerUser(@RequestBody Map<String, String> request) {
        try {
            return ResponseEntity.ok(authService.register(request));
        } catch (AuthService.RegistrationForbiddenException exception) {
            logger.warn("Registration request rejected: {}", exception.getMessage());
            return ResponseEntity.status(403).body(Map.of("error", exception.getMessage()));
        } catch (IllegalArgumentException exception) {
            logger.warn("Invalid registration request: {}", exception.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", exception.getMessage()));
        }
    }

    @PostMapping({"/login", "/api/auth/login"})
    public ResponseEntity<?> authenticateUser(@RequestBody Map<String, String> request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.get("email"), request.get("password"))
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        Long personId = userRepository.findByEmail(authentication.getName())
                .map(user -> user.getPersonId())
                .orElse(null);
        String jwt = jwtUtils.generateJwtToken((UserDetails) authentication.getPrincipal(), personId);

        logger.info("User authentication succeeded");
        return ResponseEntity.ok(Map.of("token", jwt));
    }
}
