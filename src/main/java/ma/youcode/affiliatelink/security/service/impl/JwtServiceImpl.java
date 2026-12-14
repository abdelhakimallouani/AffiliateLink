package ma.youcode.affiliatelink.security.service.impl;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.profile.entity.Profile;
import ma.youcode.affiliatelink.profile.repository.ProfileRepository;
import ma.youcode.affiliatelink.security.service.JwtService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JwtServiceImpl implements JwtService {

        private final ProfileRepository profileRepository;

        @Value("${jwt.secret}")
        private String secret;

        @Value("${jwt.expiration}")
        private long expiration;

        private SecretKey getSigningKey() {
                byte[] keyBytes = Decoders.BASE64.decode(secret);
                return Keys.hmacShaKeyFor(keyBytes);
        }

        @Override
        public String generateAccessToken(UserDetails userDetails) {

                Date now = new Date();

                Profile profile = profileRepository
                                .findByEmailIgnoreCase(userDetails.getUsername().trim())
                                .orElseThrow(() -> new IllegalStateException("Profile not found"));

                List<String> authorities = userDetails.getAuthorities()
                                .stream()
                                .map(GrantedAuthority::getAuthority)
                                .toList();

                return Jwts.builder()
                                .subject(userDetails.getUsername())
                                .claim("profileId", profile.getId())
                                .claim("authorities", authorities)
                                .issuedAt(now)
                                .expiration(new Date(now.getTime() + expiration))
                                .signWith(getSigningKey(), Jwts.SIG.HS256)
                                .compact();
        }

        @Override
        public String extractUsername(String token) {

                return Jwts.parser()
                                .verifyWith(getSigningKey())
                                .build()
                                .parseSignedClaims(token)
                                .getPayload()
                                .getSubject();
        }
}
