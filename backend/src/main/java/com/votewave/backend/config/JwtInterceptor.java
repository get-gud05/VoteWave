package com.votewave.backend.config;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.votewave.backend.service.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtService jwtService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        if ("GET".equalsIgnoreCase(request.getMethod()) && request.getRequestURI().equals("/candidates")) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"message\":\"Missing or invalid token\"}");
            return false;
        }

        String token = authHeader.substring(7);
        try {
            DecodedJWT jwt = jwtService.verifyToken(token);
            String userId = jwt.getSubject();
            String role = jwt.getClaim("role").asString();

            String uri = request.getRequestURI();
            if ((uri.startsWith("/admin") || uri.startsWith("/candidates")) && !"admin".equals(role)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"message\":\"Admin access required\"}");
                return false;
            }

            request.setAttribute("userId", userId);
            request.setAttribute("role", role);
            return true;

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"message\":\"Invalid or expired token\"}");
            return false;
        }
    }
}