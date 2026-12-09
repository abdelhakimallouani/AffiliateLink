package ma.youcode.affiliatelink.affiliate.controller;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.dto.response.ClickRedirect;
import ma.youcode.affiliatelink.affiliate.service.TrackingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class RedirectionController {

    private final TrackingService trackingService;

    @GetMapping("/r/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code, HttpServletRequest request) {

        String ipAddress = request.getRemoteAddr();

        ClickRedirect result = trackingService.registerClick(code, ipAddress);

        return ResponseEntity.status(HttpStatus.FOUND).header(HttpHeaders.LOCATION, result.destinationUrl()).build();
    }
}
