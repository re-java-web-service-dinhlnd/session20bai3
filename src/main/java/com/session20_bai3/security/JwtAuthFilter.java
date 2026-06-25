package com.session20_bai3.security;

import com.session20_bai3.entity.AppUser;
import com.session20_bai3.repository.AppUserRepository;
import com.session20_bai3.repository.UserTokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final UserTokenRepository userTokenRepository;
    private final AppUserRepository appUserRepository;

    public JwtAuthFilter(JwtService jwtService, CustomUserDetailsService userDetailsService,
                         UserTokenRepository userTokenRepository, AppUserRepository appUserRepository) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.userTokenRepository = userTokenRepository;
        this.appUserRepository = appUserRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        String username = jwtService.extractUsername(token);

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            AppUser appUser = appUserRepository.findByUsername(username).orElse(null);
            if (appUser == null) {
                filterChain.doFilter(request, response);
                return;
            }

            boolean hasActiveToken = !userTokenRepository.findAllByUserIdAndIsRevokedFalse(appUser.getId()).isEmpty();

            if (jwtService.isTokenValid(token, userDetails.getUsername()) && hasActiveToken) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        filterChain.doFilter(request, response);
    }
}
