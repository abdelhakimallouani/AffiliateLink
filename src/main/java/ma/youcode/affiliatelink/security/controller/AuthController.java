package ma.youcode.affiliatelink.security.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import ma.youcode.affiliatelink.profile.dto.AdvertiserResponse;
import ma.youcode.affiliatelink.profile.dto.PublisherResponse;
import ma.youcode.affiliatelink.security.dto.request.RegisterAdvertiserRequest;
import ma.youcode.affiliatelink.security.dto.request.RegisterPublisherRequest;
import ma.youcode.affiliatelink.security.service.AuthService;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/publishers")
    public ResponseEntity<PublisherResponse> registerPublisher(
            @Valid @RequestBody RegisterPublisherRequest request) {

        PublisherResponse response = authService.registerPublisher(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/advertisers")
    public ResponseEntity<AdvertiserResponse> registerAdvertiser(
            @Valid @RequestBody RegisterAdvertiserRequest request) {

        AdvertiserResponse response = authService.registerAdvertiser(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
