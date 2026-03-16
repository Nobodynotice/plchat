package com.easychat.entity.enums;

public enum AppUpdateFileTypeEnum {
    LOCAL(0, "本地"),   // 本地文件类型
    OUTER_LINK(1, "外链"); // 外部链接文件类型

    private Integer type;
    private String description;

    // 构造方法
    AppUpdateFileTypeEnum(int type, String description) {
        this.type = type;
        this.description = description;
    }

    // 获取类型
    public Integer getType() {
        return type;
    }

    // 获取描述
    public String getDescription() {
        return description;
    }

    // 根据类型获取对应的枚举值
    public static AppUpdateFileTypeEnum getByType(Integer type) {
        for (AppUpdateFileTypeEnum at : AppUpdateFileTypeEnum.values()) {
            if (at.type.equals(type)) {
                return at;
            }
        }
        return null;
    }
}