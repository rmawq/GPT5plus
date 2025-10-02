package com.example.cloud.domain;

public class SharePermission {
    private boolean allowDownload;
    private boolean allowUpload;
    private boolean allowModify;
    private boolean allowMutualView;
    private boolean open; // for department folders

    public SharePermission() {
    }

    public SharePermission(boolean allowDownload, boolean allowUpload, boolean allowModify, boolean allowMutualView, boolean open) {
        this.allowDownload = allowDownload;
        this.allowUpload = allowUpload;
        this.allowModify = allowModify;
        this.allowMutualView = allowMutualView;
        this.open = open;
    }

    public boolean isAllowDownload() {
        return allowDownload;
    }

    public void setAllowDownload(boolean allowDownload) {
        this.allowDownload = allowDownload;
    }

    public boolean isAllowUpload() {
        return allowUpload;
    }

    public void setAllowUpload(boolean allowUpload) {
        this.allowUpload = allowUpload;
    }

    public boolean isAllowModify() {
        return allowModify;
    }

    public void setAllowModify(boolean allowModify) {
        this.allowModify = allowModify;
    }

    public boolean isAllowMutualView() {
        return allowMutualView;
    }

    public void setAllowMutualView(boolean allowMutualView) {
        this.allowMutualView = allowMutualView;
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }
}
