package com.attendease.security;

import com.attendease.entity.AppUser;
import com.attendease.entity.UserRole;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {

    private static final String HEADER = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
    private static final Pattern SUBJECT = Pattern.compile("\"sub\":\"([0-9a-fA-F-]{36})\"");
    private static final Pattern ROLE = Pattern.compile("\"role\":\"(STUDENT|FACULTY|ADMIN)\"");
    private static final Pattern EXPIRY = Pattern.compile("\"exp\":([0-9]+)");

    private final byte[] secret;
    private final long ttlSeconds;

    public JwtTokenService(@Value("${attendease.jwt.secret}") String encodedSecret,
                           @Value("${attendease.jwt.ttl-seconds:7200}") long ttlSeconds) {
        this.secret = Base64.getDecoder().decode(encodedSecret);
        if (secret.length < 32) {
            throw new IllegalArgumentException("JWT secret must decode to at least 32 bytes.");
        }
        this.ttlSeconds = ttlSeconds;
    }

    public IssuedToken issue(AppUser user) {
        long expiry = Instant.now().plusSeconds(ttlSeconds).getEpochSecond();
        String payload = "{\"sub\":\"" + user.getId() + "\",\"role\":\"" + user.getRole()
                + "\",\"exp\":" + expiry + "}";
        String body = HEADER + "." + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return new IssuedToken(body + "." + sign(body), Instant.ofEpochSecond(expiry));
    }

    public Optional<UserPrincipal> verify(String token) {
        try {
            String[] parts = token.split("\\.", -1);
            if (parts.length != 3 || !parts[0].equals(HEADER)) return Optional.empty();
            String body = parts[0] + "." + parts[1];
            byte[] provided = Base64.getUrlDecoder().decode(parts[2]);
            byte[] expected = Base64.getUrlDecoder().decode(sign(body));
            if (!MessageDigest.isEqual(provided, expected)) return Optional.empty();
            String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            String subject = find(SUBJECT, payload);
            String role = find(ROLE, payload);
            String expiry = find(EXPIRY, payload);
            if (Instant.now().getEpochSecond() >= Long.parseLong(expiry)) return Optional.empty();
            return Optional.of(new UserPrincipal(UUID.fromString(subject), UserRole.valueOf(role)));
        } catch (RuntimeException ex) {
            return Optional.empty();
        }
    }

    private String sign(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("JWT signing is unavailable.", ex);
        }
    }

    private String find(Pattern pattern, String payload) {
        Matcher matcher = pattern.matcher(payload);
        if (!matcher.find()) throw new IllegalArgumentException("Required JWT claim is missing.");
        return matcher.group(1);
    }

    public record IssuedToken(String value, Instant expiresAt) {}
}
