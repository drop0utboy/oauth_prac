package com.example.demo.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OAuthUserLinkService {

    private final JdbcTemplate jdbc;

    private Optional<Long> findUserIdByProviderSubject(String provider, String subject) {
        try {
            Long id = jdbc.queryForObject(
                "SELECT user_id FROM user_identities WHERE provider = ? AND subject = ?",
                Long.class, provider, subject
            );
            return Optional.ofNullable(id);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    private Long insertUserAndReturnId(String uid) {
        return jdbc.queryForObject(
            "INSERT INTO users(uid) VALUES (?) RETURNING user_id",
            Long.class, uid
        );
    }

    private void linkIdentity(long userId, String provider, String subject) {
        jdbc.update(
            "INSERT INTO user_identities(user_id, provider, subject) VALUES(?, ?, ?)",
            userId, provider, subject
        );
    }

    private void touchLastLogin(long userId) {
        jdbc.update("UPDATE users SET last_login_at = now() WHERE user_id = ?", userId);
    }

    /**
     * Google OAuth 사용자 정보를 DB에 업서트하고 내부 user_id 반환
     * @param provider "google"
     * @param sub      Google OIDC "sub" (고유 식별자)
     * @param email    구글 이메일 (있으면 uid로 사용 권장)
     * @return user_id
     */
    @Transactional
    public long upsertGoogleUser(String provider, String sub, String email) {
        String uid = (email != null && !email.isBlank()) ? email : ("google:" + sub);

        Long userId = findUserIdByProviderSubject(provider, sub).orElseGet(() -> {
            Long newId = insertUserAndReturnId(uid);
            linkIdentity(newId, provider, sub);
            return newId;
        });

        touchLastLogin(userId);
        return userId;
    }
}
