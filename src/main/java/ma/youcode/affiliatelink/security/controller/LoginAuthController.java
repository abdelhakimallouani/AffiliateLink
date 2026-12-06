package ma.youcode.affiliatelink.security.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.security.dto.request.LoginRequest;
import ma.youcode.affiliatelink.security.dto.response.AuthResponse;
import ma.youcode.affiliatelink.security.service.LoginService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class LoginAuthController {

    private final LoginService loginService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest requestDTO
    ) {

        return ResponseEntity.ok(
                loginService.login(requestDTO)
        );
    }
}