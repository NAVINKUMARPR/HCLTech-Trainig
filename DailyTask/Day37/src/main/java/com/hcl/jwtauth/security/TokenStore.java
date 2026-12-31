package com.hcl.jwtauth.security;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Tracks active refresh token IDs and revoked access token IDs (for logout).
 */
@Component
public class TokenStore {

    private final Map<String, String> activeRefreshTokens = new ConcurrentHashMap<>();
    private final Set<String> revokedAccessJtis = ConcurrentHashMap.newKeySet();

    public void saveRefreshToken(String jti, String username) {
        activeRefreshTokens.put(jti, username);
    }

    public boolean isRefreshTokenActive(String jti) {
        return jti != null && activeRefreshTokens.containsKey(jti);
    }

    public void revokeRefreshToken(String jti) {
        if (jti != null) {
            activeRefreshTokens.remove(jti);
        }
    }

    public void revokeAccessToken(String jti) {
        if (jti != null) {
            revokedAccessJtis.add(jti);
        }
    }

    public boolean isAccessTokenRevoked(String jti) {
        return jti != null && revokedAccessJtis.contains(jti);
    }
}
