package com.project.aijobportal.auth;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                   HttpServletResponse response,
                                   FilterChain filterChain)
            throws ServletException, IOException {

        // 🔥 ADDED: Allow public endpoints (no token needed)
        String path = request.getRequestURI();

        // 🔥 NEW FIX: Allow home page (IMPORTANT)
        if (path.equals("/") || path.equals("/index.html")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 🔥 FINAL FIX: Allow FRONTEND PAGES (IMPORTANT)
        if (path.startsWith("/dashboard.html") ||   // 🔥 ADDED
            path.startsWith("/recruiter.html") ||   // 🔥 ADDED
            path.startsWith("/")) {                 // 🔥 ADDED (covers static files)

            filterChain.doFilter(request, response);
            return;
        }

        // 🔥 EXISTING BLOCK (unchanged)
        if (path.startsWith("/api/auth") ||
            path.startsWith("/ai") ||             
            path.startsWith("/jobs") ||           
            path.startsWith("/applications") ||   
            path.startsWith("/index.html") ||
            path.startsWith("/login.html") ||
            path.startsWith("/register.html") ||
            path.startsWith("/forgot.html") ||
            path.startsWith("/css") ||
            path.startsWith("/js")) {

            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        // ❌ ADDED: Block if no token
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Missing Token");
            return;
        }

        String token = authHeader.substring(7);

        String username = null;

        try {
            username = jwtUtil.extractUsername(token);
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("Invalid Token");
            return;
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            if (jwtUtil.validateToken(token)) {

                String role = jwtUtil.extractRole(token);

                System.out.println("ROLE FROM TOKEN: " + role);

                SimpleGrantedAuthority authority =
                        new SimpleGrantedAuthority("ROLE_" + role);

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                username,
                                null,
                                List.of(authority)
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authToken);
            } else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Invalid Token");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}