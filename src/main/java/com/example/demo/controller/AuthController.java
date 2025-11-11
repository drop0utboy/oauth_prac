package com.example.demo.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    /**
     * 현재 로그인 사용자 정보 조회
     * - app_user_id: 내부 DB user_id
     * - email, name, picture: 구글 프로필
     */
    @GetMapping("/me")
    public Map<String, Object> me() {
        Map<String, Object> result = new HashMap<>();
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        
        if (auth == null || !auth.isAuthenticated()) {
            result.put("authenticated", false);
            result.put("error", "Not authenticated");
            return result;
        }
        
        // OAuth2AuthenticationToken 확인
        if (auth instanceof OAuth2AuthenticationToken) {
            OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) auth;
            Map<String, Object> userAttrs = token.getPrincipal().getAttributes();
            
            result.put("authenticated", true);
            result.put("name", userAttrs.getOrDefault("name", "Unknown"));
            result.put("email", userAttrs.getOrDefault("email", "Unknown"));
            result.put("picture", userAttrs.getOrDefault("picture", ""));
            result.put("sub", userAttrs.getOrDefault("sub", ""));
            result.put("app_user_id", userAttrs.getOrDefault("app_user_id", -1));
            result.put("authorities", auth.getAuthorities());
        } else {
            // OIDC_USER 권한이 있으면 인증된 것
            result.put("authenticated", true);
            result.put("name", auth.getName());
            result.put("authorities", auth.getAuthorities());
            result.put("principal_type", auth.getPrincipal().getClass().getSimpleName());
        }
        
        return result;
    }
}
