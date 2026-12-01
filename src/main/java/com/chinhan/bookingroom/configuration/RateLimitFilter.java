package com.chinhan.bookingroom.configuration;

import com.chinhan.bookingroom.dto.ApiResponse;
import com.chinhan.bookingroom.exception.ErrorCode;
import com.chinhan.bookingroom.service.RateLimitService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RateLimitFilter extends OncePerRequestFilter {
    RateLimitService rateLimitService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String ip = getClientIp(request);
        String path = request.getRequestURI();

        if(path.equals("/booking/auth/token")){
            try {
                if(!rateLimitService.allowLogin(ip)){
                    reject(response, ErrorCode.TOO_MANY_REQUEST, 429);
                    return;
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }else if(path.startsWith("/booking/auth/outbound/authentication")|| path.startsWith("/booking/auth/github/callback")){
            try {
                if(!rateLimitService.allowLoginOauth(ip)){
                    reject(response, ErrorCode.TOO_MANY_REQUEST, 429);
                    return;
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }else if(isAuthenticated()){
            String userId = getUserId();
            try {
                if(!rateLimitService.allowByUserId(userId)){
                    reject(response, ErrorCode.TOO_MANY_REQUEST, 429);
                    return;
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }else{
            try {
                if(!rateLimitService.allowByIp(ip)){
                    reject(response, ErrorCode.TOO_MANY_REQUEST, 429);
                    return;
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        filterChain.doFilter(request, response);
    }

    private boolean isAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null
                && auth.isAuthenticated()
                && auth.getPrincipal() instanceof Jwt;
    }

    private String getUserId() {
        Jwt jwt = (Jwt) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
        return jwt.getSubject();
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        return (xff != null) ? xff.split(",")[0] : request.getRemoteAddr();
    }

    private void reject(HttpServletResponse response, ErrorCode errorCode, int httpStatus) throws IOException {
        ApiResponse<Object> apiResponse = ApiResponse.builder()
                .code(errorCode.getCode())
                .result(errorCode.getMessage())
                .build();

        response.setStatus(httpStatus);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.writeValue(response.getWriter(), apiResponse);

    }
}
