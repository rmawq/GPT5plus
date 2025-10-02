package com.example.cloud.dto;

import jakarta.validation.constraints.NotNull;

import java.util.HashSet;
import java.util.Set;

public class ShareFolderRequest {
    @NotNull
    private Boolean allowDownload;
    @NotNull
    private Boolean allowUpload;
    @NotNull
    private Boolean allowModify;
    @NotNull
    private Boolean allowMutualView;
    private Boolean open;
    private Set<String> userIds = new HashSet<>();
    private Set<String> departmentIds = new HashSet<>();
    private Boolean shareToAll;

    public Boolean getAllowDownload() {
        return allowDownload;
    }

    public void setAllowDownload(Boolean allowDownload) {
        this.allowDownload = allowDownload;
    }

    public Boolean getAllowUpload() {
        return allowUpload;
    }

    public void setAllowUpload(Boolean allowUpload) {
        this.allowUpload = allowUpload;
    }

    public Boolean getAllowModify() {
        return allowModify;
    }

    public void setAllowModify(Boolean allowModify) {
        this.allowModify = allowModify;
    }

    public Boolean getAllowMutualView() {
        return allowMutualView;
    }

    public void setAllowMutualView(Boolean allowMutualView) {
        this.allowMutualView = allowMutualView;
    }

    public Boolean getOpen() {
        return open;
    }

    public void setOpen(Boolean open) {
        this.open = open;
    }

    public Set<String> getUserIds() {
        return userIds;
    }

    public void setUserIds(Set<String> userIds) {
        this.userIds = userIds;
    }

    public Set<String> getDepartmentIds() {
        return departmentIds;
    }

    public void setDepartmentIds(Set<String> departmentIds) {
        this.departmentIds = departmentIds;
    }

    public Boolean getShareToAll() {
        return shareToAll;
    }

    public void setShareToAll(Boolean shareToAll) {
        this.shareToAll = shareToAll;
    }
}
