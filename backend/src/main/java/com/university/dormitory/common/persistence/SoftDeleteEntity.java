package com.university.dormitory.common.persistence;

import com.baomidou.mybatisplus.annotation.TableLogic;

public abstract class SoftDeleteEntity extends BaseEntity {
    @TableLogic
    private Boolean deleted;

    public Boolean getDeleted() { return deleted; }
    public void setDeleted(Boolean deleted) { this.deleted = deleted; }
}
