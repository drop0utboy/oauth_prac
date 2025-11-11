package com.example.demo.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final OAuthUserLinkService linkService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest req) {
        // 구글 프로필 가져오기
        DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
        OAuth2User user = delegate.loadUser(req);
        
        log.info("=== OAuth2 User Loaded ===");
        log.info("User Attributes: {}", user.getAttributes());

        // 구글 표준 OIDC 클레임
        String sub = String.valueOf(user.getAttribute("sub"));          // 고유 ID
        String email = user.getAttribute("email") != null ? String.valueOf(user.getAttribute("email")) : "unknown@google.com";
        String name = user.getAttribute("name") != null ? String.valueOf(user.getAttribute("name")) : "Google User";
        String picture = user.getAttribute("picture") != null ? String.valueOf(user.getAttribute("picture")) : "";

        log.info("Parsed OAuth2 User - sub: {}, email: {}, name: {}", sub, email, name);

        // DB 업서트
        long appUserId = 0;
        try {
            appUserId = linkService.upsertGoogleUser("google", sub, email);
            log.info("Upserted user with appUserId: {}", appUserId);
        } catch (Exception ex) {
            log.warn("Failed to upsert OAuth2 user to DB, but proceeding with login", ex);
            appUserId = -1; // 실패 시 임시 ID 사용
        }

        // 애플리케이션에서 쓰기 쉬운 attribute 합치기
        Map<String, Object> attrs = new HashMap<>(user.getAttributes());
        attrs.put("app_user_id", appUserId);
        attrs.put("email", email);
        attrs.put("name", name);
        attrs.put("picture", picture);

        // nameAttributeKey는 "sub" 사용 (고정)
        return new DefaultOAuth2User(
            AuthorityUtils.createAuthorityList("ROLE_USER"),
            attrs,
            "sub"
        );
    }
}
