package com.alonzo.citeval;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AdminAuthController {

    private final AdminAuthService authService;

    // Dependency Injection via Constructor
    public AdminAuthController(AdminAuthService authService) {
        this.authService = authService;
    }

    // Records for clean JSON mapping
    public record LoginRequest(String username, String password) {}
    public record LoginResponse(String token) {}

    @PostMapping("/admin-login")
    public LoginResponse adminLogin(@RequestBody LoginRequest req) {
        String token = authService.authenticate(req.username(), req.password());

        if (token == null) {
            // Throwing 401 Unauthorized
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        return new LoginResponse(token);
    }
}