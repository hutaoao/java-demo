package com.hutao.backend.framework.jwt;

import com.hutao.backend.common.context.LoginUser;
import com.hutao.backend.common.exception.BusinessException;
import com.hutao.backend.common.exception.ErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具：签发与解析 token。
 *
 * <p>token 里放 userId / username / role；服务端不存会话，所以天然支持多账号同时登录。
 * 密钥和有效期来自 {@code application.yml} 的 {@code app.jwt.*}。
 *
 * @author hutao
 * @since 0.0.1-SNAPSHOT
 */
@Component  // Spring：注册为 Bean
public class JwtUtils {

    private final SecretKey key;

    private final long expireMillis;

    public JwtUtils(@Value("${app.jwt.secret}") String secret,  // Spring：从配置读取签名密钥
                    @Value("${app.jwt.expire-minutes}") long expireMinutes) {  // Spring：读取有效期（分钟）
        // HS256 要求密钥至少 32 字节
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireMillis = expireMinutes * 60_000L;
    }

    /**
     * 签发 token。
     *
     * @param user 登录用户
     * @return JWT 字符串
     */
    public String generate(LoginUser user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(user.username())
                .claim("userId", user.id())
                .claim("role", user.role())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expireMillis))
                .signWith(key)
                .compact();
    }

    /**
     * 解析并校验 token。
     *
     * @param token JWT 字符串
     * @return 登录用户
     */
    public LoginUser parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Object rawUserId = claims.get("userId");
            if (!(rawUserId instanceof Number userId)) {
                throw new BusinessException(ErrorCode.TOKEN_INVALID);
            }
            return new LoginUser(userId.longValue(), claims.getSubject(), claims.get("role", String.class));
        } catch (JwtException | IllegalArgumentException e) {
            // 签名不对、过期、格式错误，统一按 token 无效处理
            throw new BusinessException(ErrorCode.TOKEN_INVALID);
        }
    }

    /**
     * token 有效期（秒）。
     *
     * @return 有效秒数
     */
    public long getExpireSeconds() {
        return expireMillis / 1000;
    }
}
