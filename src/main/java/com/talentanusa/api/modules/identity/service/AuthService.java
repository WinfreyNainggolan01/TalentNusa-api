package com.talentanusa.api.modules.identity.service;

import com.talentanusa.api.modules.identity.api.AuthDtos.AuthTokenResponse;
import com.talentanusa.api.modules.identity.api.AuthDtos.LoginRequest;
import com.talentanusa.api.modules.identity.api.AuthDtos.RefreshRequest;
import com.talentanusa.api.modules.identity.api.AuthDtos.UserProfileResponse;
import com.talentanusa.api.modules.identity.domain.Account;
import com.talentanusa.api.modules.identity.domain.RefreshToken;
import com.talentanusa.api.modules.identity.repository.AccountRepository;
import com.talentanusa.api.modules.identity.repository.RefreshTokenRepository;
import com.talentanusa.api.modules.identity.security.AccountPrincipal;
import com.talentanusa.api.modules.identity.security.JwtService;
import com.talentanusa.api.shared.exception.AppException;
import com.talentanusa.api.shared.exception.ResourceNotFoundException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final AccountRepository accountRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;

    @Value("${app.security.jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    @Transactional
    public AuthTokenResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        AccountPrincipal principal = (AccountPrincipal) authentication.getPrincipal();
        Account account = accountRepository.findById(principal.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", principal.getAccountId()));

        account.setLastLoginAt(Instant.now());
        refreshTokenRepository.revokeAllByAccountId(account.getId());

        return issueTokens(account, principal);
    }

    @Transactional
    public AuthTokenResponse refresh(RefreshRequest request) {
        String tokenHash = sha256(request.refreshToken());
        RefreshToken stored = refreshTokenRepository.findByTokenHashAndRevokedFalse(tokenHash)
                .orElseThrow(() -> new AppException(
                        HttpStatus.UNAUTHORIZED,
                        "INVALID_REFRESH_TOKEN",
                        "Refresh token is invalid or revoked"
                ));

        if (stored.getExpiresAt().isBefore(Instant.now())) {
            stored.setRevoked(true);
            throw new AppException(
                    HttpStatus.UNAUTHORIZED,
                    "EXPIRED_REFRESH_TOKEN",
                    "Refresh token has expired"
            );
        }

        stored.setRevoked(true);
        Account account = stored.getAccount();
        AccountPrincipal principal = new AccountPrincipal(account);
        return issueTokens(account, principal);
    }

    @Transactional
    public void logout(UUID accountId) {
        refreshTokenRepository.revokeAllByAccountId(accountId);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(AccountPrincipal principal) {
        return new UserProfileResponse(
                principal.getAccountId(),
                principal.getEmail(),
                principal.getFullName(),
                principal.getAuthorities().stream()
                        .map(a -> a.getAuthority().replace("ROLE_", ""))
                        .toList()
        );
    }

    private AuthTokenResponse issueTokens(Account account, AccountPrincipal principal) {
        String accessToken = jwtService.generateAccessToken(principal);
        String rawRefreshToken = UUID.randomUUID() + "." + UUID.randomUUID();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setAccount(account);
        refreshToken.setTokenHash(sha256(rawRefreshToken));
        refreshToken.setExpiresAt(Instant.now().plusMillis(refreshExpirationMs));
        refreshTokenRepository.save(refreshToken);

        return new AuthTokenResponse(
                accessToken,
                rawRefreshToken,
                "Bearer",
                jwtService.getAccessExpirationSeconds(),
                getProfile(principal)
        );
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }
}

