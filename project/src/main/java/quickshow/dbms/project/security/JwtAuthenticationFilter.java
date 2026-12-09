package quickshow.dbms.project.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // No token: let Spring Security decide whether the endpoint
        // requires authentication.
        if (authHeader == null || authHeader.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        // An Authorization header was supplied, but it is not a Bearer token.
        if (!authHeader.startsWith("Bearer ")
                || authHeader.substring(7).isBlank()) {
            SecurityContextHolder.clearContext();
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or missing bearer token"
            );
            return;
        }

        String token = authHeader.substring(7).trim();

        // Do not overwrite an authentication already established upstream.
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            if (jwtService.isCustomerTokenValid(token)) {
                AuthenticatedCustomer customer =
                        new AuthenticatedCustomer(
                                jwtService.extractUserId(token),
                                jwtService.extractEmail(token)
                        );

                var authentication =
                        new UsernamePasswordAuthenticationToken(
                                customer,
                                null,
                                List.of(
                                        new SimpleGrantedAuthority("CUSTOMER")
                                )
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

            } else if (jwtService.isAdminTokenValid(token)) {
                String role = jwtService.extractRole(token);

                AuthenticatedAdmin admin =
                        new AuthenticatedAdmin(
                                jwtService.extractAdminId(token),
                                jwtService.extractEmail(token),
                                role
                        );

                var authentication =
                        new UsernamePasswordAuthenticationToken(
                                admin,
                                null,
                                List.of(new SimpleGrantedAuthority(role))
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

            } else {
                // Invalid signature, expired token, wrong token type,
                // missing claims, or invalid identity/role.
                SecurityContextHolder.clearContext();
                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Invalid or expired token"
                );
                return;
            }

        } catch (RuntimeException ex) {
            // Malformed claims must never create an authenticated principal.
            SecurityContextHolder.clearContext();
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired token"
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}