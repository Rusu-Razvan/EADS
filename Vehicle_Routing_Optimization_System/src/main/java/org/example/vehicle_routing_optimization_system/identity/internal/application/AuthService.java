package org.example.vehicle_routing_optimization_system.identity.internal.application;

import org.example.vehicle_routing_optimization_system.customers.api.CustomerManagement;
import org.example.vehicle_routing_optimization_system.customers.api.CustomerProfile;
import org.example.vehicle_routing_optimization_system.fleet.api.DriverManagement;
import org.example.vehicle_routing_optimization_system.fleet.api.DriverProfile;
import org.example.vehicle_routing_optimization_system.identity.internal.domain.model.Role;
import org.example.vehicle_routing_optimization_system.identity.internal.domain.model.User;
import org.example.vehicle_routing_optimization_system.identity.internal.infrastructure.persistence.UserRepository;
import org.example.vehicle_routing_optimization_system.persons.api.PersonManagement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final CustomerManagement customerManagement;
    private final DriverManagement driverManagement;
    private final PersonManagement personManagement;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, CustomerManagement customerManagement,
                       DriverManagement driverManagement, PersonManagement personManagement,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerManagement = customerManagement;
        this.driverManagement = driverManagement;
        this.personManagement = personManagement;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Map<String, Object> register(Map<String, String> request) {
        String email = required(request, "email");
        String password = required(request, "password");

        if (userRepository.findByEmail(email).isPresent() || personManagement.existsByEmail(email)) {
            throw new IllegalArgumentException("Emailul este deja folosit!");
        }

        Role role = parseRole(request.getOrDefault("role", "ROLE_CUSTOMER"));
        if (role != Role.ROLE_CUSTOMER && role != Role.ROLE_DRIVER) {
            throw new RegistrationForbiddenException(
                    "Prin auto-inregistrare sunt permise doar rolurile CUSTOMER si DRIVER.");
        }

        User user = new User();
        user.setEmail(email);
        user.setUsername(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);

        Long profileId;
        if (role == Role.ROLE_CUSTOMER) {
            CustomerProfile profile = customerManagement.createProfile(
                    required(request, "name"),
                    email,
                    request.get("phone"),
                    required(request, "address"),
                    requiredInteger(request, "x"),
                    requiredInteger(request, "y"));
            user.setPersonId(profile.personId());
            profileId = profile.id();
        } else {
            DriverProfile profile = driverManagement.createProfile(
                    required(request, "name"), email, request.get("phone"));
            user.setPersonId(profile.personId());
            profileId = profile.id();
        }

        userRepository.save(user);
        logger.info("Registered profile {} with role {}", profileId, role);
        return Map.of("message", "Utilizator inregistrat cu succes!",
                "role", role.name(), "profileId", profileId);
    }

    private Role parseRole(String requestedRole) {
        try {
            if (requestedRole == null || requestedRole.isBlank()) {
                throw new IllegalArgumentException("Rol invalid.");
            }
            String normalizedRole = requestedRole.toUpperCase();
            return Role.valueOf(normalizedRole.startsWith("ROLE_")
                    ? normalizedRole : "ROLE_" + normalizedRole);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Rol invalid.");
        }
    }

    private String required(Map<String, String> request, String field) {
        String value = request.get(field);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Campul '" + field + "' este obligatoriu.");
        }
        return value;
    }

    private Integer requiredInteger(Map<String, String> request, String field) {
        try {
            return Integer.valueOf(required(request, field));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Campul '" + field + "' trebuie sa fie numar intreg.");
        }
    }

    public static class RegistrationForbiddenException extends RuntimeException {
        public RegistrationForbiddenException(String message) {
            super(message);
        }
    }
}
