package com.easychat.entity.vo;

import java.io.Serializable;
import java.util.List;

/**
 * App更新信息 value object
 */
public class AppUpdateVO implements Serializable {

    private static final long serialVersionUID = 4756060542150096340L;

    private Integer id;

    // 版本号，如 1.0.3
    private String version;

    // 更新列表，描述本次更新的各条内容
    private List<String> updateList;

    // 应用包大小，单位字节
    private Long size;

    // 文件名（下载时使用）
    private String fileName;

    // 文件类型（例如 1：APK，2：DEX，等自定义枚举）
    private Integer fileType;

    // 外部链接（如果有直链下载）
    private String outerLink;

    // 构造函数
    public AppUpdateVO() {
    }

    // 省略：若使用 Lombok，则可用 @Data @NoArgsConstructor @AllArgsConstructor

    // Getter 与 Setter
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public List<String> getUpdateList() {
        return updateList;
    }

    public void setUpdateList(List<String> updateList) {
        this.updateList = updateList;
    }

    public Long getSize() {
        return size;
    }

    public void setSize(Long size) {
        this.size = size;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Integer getFileType() {
        return fileType;
    }

    public void setFileType(Integer fileType) {
        this.fileType = fileType;
    }

    public String getOuterLink() {
        return outerLink;
    }

    public void setOuterLink(String outerLink) {
        this.outerLink = outerLink;
    }
}