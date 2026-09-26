package com.university.dormitory.module.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.university.dormitory.common.persistence.SoftDeleteEntity;

@TableName("sys_user")
public class UserEntity extends SoftDeleteEntity {
    private String username;
    private String passwordHash;
    private String displayName;
    private String phone;
    private String emergencyContact;
    private Long avatarFileId;
    private Boolean enabled;
    private Boolean mustChangePassword;
    private Integer securityVersion;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    public Long getAvatarFileId() { return avatarFileId; }
    public void setAvatarFileId(Long avatarFileId) { this.avatarFileId = avatarFileId; }
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    public Boolean getMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(Boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }
    public Integer getSecurityVersion() { return securityVersion; }
    public void setSecurityVersion(Integer securityVersion) { this.securityVersion = securityVersion; }
}
