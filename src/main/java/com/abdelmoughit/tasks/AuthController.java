package com.abdelmoughit.tasks;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/api/auth")
class AuthController {
    private final AccountRepository accounts;
    private final PasswordEncoder passwords;
    private final JwtEncoder tokens;
    private final String dummyHash;
    AuthController(AccountRepository accounts, PasswordEncoder passwords, JwtEncoder tokens) {
        this.accounts=accounts; this.passwords=passwords; this.tokens=tokens;
        this.dummyHash=passwords.encode(java.util.UUID.randomUUID().toString());
    }
    record Credentials(@NotBlank @Email @Size(max=254) String email,
                       @NotBlank @Size(min=12,max=72) String password) {}
    record Token(String accessToken, String tokenType, long expiresIn) {}
    private String email(Credentials c) { return c.email().strip().toLowerCase(Locale.ROOT); }
    private void checkPassword(Credentials c) {
        if (c.password().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password exceeds 72 UTF-8 bytes");
    }
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    void register(@Valid @RequestBody Credentials c) {
        checkPassword(c);
        try { accounts.saveAndFlush(new Account(email(c), passwords.encode(c.password()))); }
        catch (DataIntegrityViolationException e) { throw new ResponseStatusException(HttpStatus.CONFLICT, "Account already exists"); }
    }
    @PostMapping("/login")
    Token login(@Valid @RequestBody Credentials c) {
        checkPassword(c);
        Account account=accounts.findByEmail(email(c)).orElse(null);
        boolean valid=passwords.matches(c.password(), account == null ? dummyHash : account.passwordHash);
        if (!valid || account == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        Instant now=Instant.now();
        JwtClaimsSet claims=JwtClaimsSet.builder().issuer("secure-task-api").subject(account.id.toString())
            .issuedAt(now).expiresAt(now.plusSeconds(900)).build();
        String token=tokens.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new Token(token,"Bearer",900);
    }
}
