package com.session20_bai3.service;

import com.session20_bai3.dto.AuthResponse;
import com.session20_bai3.dto.LoginRequest;
import com.session20_bai3.dto.RefreshRequest;
import com.session20_bai3.entity.AppUser;
import com.session20_bai3.entity.UserToken;
import com.session20_bai3.repository.AppUserRepository;
import com.session20_bai3.repository.UserTokenRepository;
import com.session20_bai3.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final UserTokenRepository userTokenRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(AppUserRepository appUserRepository, UserTokenRepository userTokenRepository,
                       JwtService jwtService, AuthenticationManager authenticationManager) {
        this.appUserRepository = appUserRepository;
        this.userTokenRepository = userTokenRepository;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        AppUser user = appUserRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String accessToken = jwtService.generateAccessToken(user.getUsername());
        String refreshToken = jwtService.generateRefreshToken(user.getUsername());

        UserToken userToken = new UserToken();
        userToken.setRefreshToken(refreshToken);
        userToken.setRevoked(false);
        userToken.setExpired(false);
        userToken.setUser(user);
        userTokenRepository.save(userToken);

        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refresh(RefreshRequest request) {
        String refreshToken = request.getRefreshToken();
        UserToken userToken = userTokenRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (userToken.isRevoked() || userToken.isExpired()) {
            throw new RuntimeException("Refresh token is invalid");
        }

        String username = jwtService.extractUsername(refreshToken);
        String newAccessToken = jwtService.generateAccessToken(username);

        return new AuthResponse(newAccessToken, refreshToken);
    }

    public void logout() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        AppUser user = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<UserToken> activeTokens = userTokenRepository.findAllByUserIdAndIsRevokedFalse(user.getId());
        activeTokens.stream().forEach(token -> {
            token.setRevoked(true);
            userTokenRepository.save(token);
        });
    }
}
