package quickshow.dbms.project.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Locale;

@Service
public class JwtService {

    // Keep this key consistent with your existing tokens for now.
    // Move it to environment configuration as a separate security fix.
    private static final String SECRET_KEY =
            "QuickShowSuperSecretKeyForJWTAuthentication2026";

    private static final long EXPIRATION_TIME =
            1000L * 60 * 60;

    private final SecretKey key;

    public JwtService() {
        this.key = Keys.hmacShaKeyFor(
                SECRET_KEY.getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateToken(Integer userId, String email) {
        Date now = new Date();

        return Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .claim("accountType", "CUSTOMER")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + EXPIRATION_TIME))
                .signWith(key)
                .compact();
    }

    public String generateAdminToken(
            Integer adminId,
            String email,
            String role
    ) {
        Date now = new Date();

        return Jwts.builder()
                .subject(email)
                .claim("adminId", adminId)
                .claim("role", normalizeRole(role))
                .claim("accountType", "ADMIN")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + EXPIRATION_TIME))
                .signWith(key)
                .compact();
    }

    public boolean isCustomerTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);

            return "CUSTOMER".equals(claims.get("accountType", String.class))
                    && isValidId(claims.get("userId"))
                    && hasValidSubject(claims);
        } catch (Exception ex) {
            return false;
        }
    }

    public boolean isAdminTokenValid(String token) {
        try {
            Claims claims = extractAllClaims(token);

            String role = claims.get("role", String.class);

            return "ADMIN".equals(claims.get("accountType", String.class))
                    && isValidId(claims.get("adminId"))
                    && hasValidSubject(claims)
                    && "ADMIN".equals(normalizeRole(role));
        } catch (Exception ex) {
            return false;
        }
    }

    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    public Integer extractUserId(String token) {
        return getIntegerClaim(extractAllClaims(token), "userId");
    }

    public Integer extractAdminId(String token) {
        return getIntegerClaim(extractAllClaims(token), "adminId");
    }

    public String extractRole(String token) {
        return normalizeRole(
                extractAllClaims(token).get("role", String.class)
        );
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private boolean hasValidSubject(Claims claims) {
        String subject = claims.getSubject();
        return subject != null && !subject.isBlank();
    }

    private boolean isValidId(Object value) {
        if (!(value instanceof Number number)) {
            return false;
        }

        long id = number.longValue();
        return id > 0 && id <= Integer.MAX_VALUE;
    }

    private Integer getIntegerClaim(Claims claims, String claimName) {
        Object value = claims.get(claimName);

        if (!(value instanceof Number number)) {
            throw new IllegalArgumentException(
                    "Invalid identity claim: " + claimName
            );
        }

        long id = number.longValue();

        if (id <= 0 || id > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Invalid identity claim: " + claimName
            );
        }

        return (int) id;
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return "";
        }

        String normalized = role.trim().toUpperCase(Locale.ROOT);

        if (normalized.startsWith("ROLE_")) {
            normalized = normalized.substring(5);
        }

        return normalized;
    }
}