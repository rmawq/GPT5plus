package com.example.cloud.domain;

import java.util.HashSet;
import java.util.Set;

public class ShareTarget {
    private final Set<String> userIds = new HashSet<>();
    private final Set<String> departmentIds = new HashSet<>();
    private boolean shareToAll;

    public Set<String> getUserIds() {
        return userIds;
    }

    public Set<String> getDepartmentIds() {
        return departmentIds;
    }

    public boolean isShareToAll() {
        return shareToAll;
    }

    public void setShareToAll(boolean shareToAll) {
        this.shareToAll = shareToAll;
    }
}
