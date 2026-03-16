package com.easychat.entity.enums;

public enum GroupStatusEnum {
    NORMAL(1, "正常"),
    DISSOLVED(0, "解散");

    private  Integer status;
    private  String description;
    private  String desc;

    GroupStatusEnum(Integer status, String description) {
        this.status = status;
        this.desc = desc;
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    public String getDescription() {
        return description;
    }

    /**
     * 根据状态值获取枚举
     */
    public static GroupStatusEnum getByStatus(Integer status) {
        if (status == null) {
            return null;
        }
        for (GroupStatusEnum item : GroupStatusEnum.values()) {
            if (item.getStatus().equals(status)) {
                return item;
            }
        }
        return null;
    }
}