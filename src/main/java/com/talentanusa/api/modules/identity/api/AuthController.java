package com.talentanusa.api.modules.identity.api;

import com.talentanusa.api.modules.identity.api.AuthDtos.AuthTokenResponse;
import com.talentanusa.api.modules.identity.api.AuthDtos.LoginRequest;
import com.talentanusa.api.modules.identity.api.AuthDtos.RefreshRequest;
import com.talentanusa.api.modules.identity.api.AuthDtos.UserProfileResponse;
import com.talentanusa.api.modules.identity.security.AccountPrincipal;
import com.talentanusa.api.modules.identity.service.AuthService;
import com.talentanusa.api.shared.api.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Identity & Auth", description = "JWT authentication, token rotation, and profile access")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Authenticate with email and password")
    public ApiResponse<AuthTokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("Authenticated successfully", authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token and issue new access token")
    public ApiResponse<AuthTokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ApiResponse.ok("Token refreshed", authService.refresh(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke active refresh tokens for current account")
    public ApiResponse<Void> logout(@AuthenticationPrincipal AccountPrincipal principal) {
        authService.logout(principal.getAccountId());
        return ApiResponse.empty("Logged out successfully");
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile")
    public ApiResponse<UserProfileResponse> me(@AuthenticationPrincipal AccountPrincipal principal) {
        return ApiResponse.ok(authService.getProfile(principal));
    }
}

