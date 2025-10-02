package com.example.cloud.domain;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Department {
    private final String id;
    private String name;
    private String parentId;
    private final Set<String> memberIds = new HashSet<>();

    public Department(String name, String parentId) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.parentId = parentId;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public Set<String> getMemberIds() {
        return memberIds;
    }
}
