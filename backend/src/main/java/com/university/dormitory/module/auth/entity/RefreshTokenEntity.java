package com.university.dormitory.module.auth.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("refresh_token")
public class RefreshTokenEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String tokenHash;
    private String familyId;
    private Integer securityVersion;
    private LocalDateTime expiresAt;
    private LocalDateTime revokedAt;
    private LocalDateTime replayedAt;
    private Long replacedByTokenId;
    private LocalDateTime createdAt;
    private String createdIp;
    private String userAgent;

    public Long getId() { return id; }
    public void setId(Long value) { id = value; }
    public Long getUserId() { return userId; }
    public void setUserId(Long value) { userId = value; }
    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String value) { tokenHash = value; }
    public String getFamilyId() { return familyId; }
    public void setFamilyId(String value) { familyId = value; }
    public Integer getSecurityVersion() { return securityVersion; }
    public void setSecurityVersion(Integer value) { securityVersion = value; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime value) { expiresAt = value; }
    public LocalDateTime getRevokedAt() { return revokedAt; }
    public void setRevokedAt(LocalDateTime value) { revokedAt = value; }
    public LocalDateTime getReplayedAt() { return replayedAt; }
    public void setReplayedAt(LocalDateTime value) { replayedAt = value; }
    public Long getReplacedByTokenId() { return replacedByTokenId; }
    public void setReplacedByTokenId(Long value) { replacedByTokenId = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) { createdAt = value; }
    public String getCreatedIp() { return createdIp; }
    public void setCreatedIp(String value) { createdIp = value; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String value) { userAgent = value; }
}
