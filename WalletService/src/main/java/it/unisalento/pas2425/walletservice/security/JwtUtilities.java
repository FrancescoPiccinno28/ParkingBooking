package it.unisalento.pas2425.walletservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Service;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

import static it.unisalento.pas2425.walletservice.security.SecurityConstants.JWT_SECRET;

@Service
public class JwtUtilities {

        private Key getSigningKey() {
            //JWT_SECRET chiave simmetrica per la criptazione
            byte[] keyBytes = JWT_SECRET.getBytes();
            return new SecretKeySpec(keyBytes, SignatureAlgorithm.HS256.getJcaName());
        }

        public String extractUsername(String token) {
            return extractClaim(token, Claims::getSubject);
        }

        public Date extractExpiration(String token) {
            return extractClaim(token, Claims::getExpiration);
        }


        private Boolean isTokenExpired(String token) {
            return extractExpiration(token).before(new Date());
        }

        // MODIFICA: generateToken ora accetta UNA singola stringa 'role'
        public String generateToken(String username, Map<String, Object> claims, String role) {
            claims.put("role", role); // MODIFICA: Inserisce il ruolo singolo sotto la chiave "role"
            return createToken(claims, username);
        }

        private String createToken(Map<String, Object> claims, String subject) {
            return Jwts.builder()
                    .setClaims(claims)
                    .setSubject(subject)
                    .setIssuedAt(new Date(System.currentTimeMillis()))
                    .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // 10 hours validity
                    .signWith(getSigningKey(), SignatureAlgorithm.HS256) // Use the signing key with the new signWith method
                    .compact();
        }


        public String extractRole(String token) {
            return extractClaim(token, claims -> claims.get("role", String.class));
        }


        public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
            final Claims claims = extractAllClaims(token);
            return claimsResolver.apply(claims);
        }

        private Claims extractAllClaims(String token) {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        }

        public Boolean validateToken(String token) {
            try {
                // Questo controllerà anche la firma e scadenza
                System.out.println("provo a validare il token");
                extractAllClaims(token);
                return !isTokenExpired(token);
            } catch (Exception e) {
                System.out.println(" fallimento nel validare il token: " + e.getMessage());
                // Token non valido: firma errata, token scaduto, malformato, ecc.
                return false;
            }
        }

}