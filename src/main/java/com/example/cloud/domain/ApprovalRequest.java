package com.example.cloud.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ApprovalRequest {
    private final String id;
    private String title;
    private String approverId;
    private Instant createdAt;
    private String content;
    private final List<String> attachmentIds = new ArrayList<>();
    private ApprovalStatus status;
    private String applicantDepartment;
    private String applicantName;
    private String applicantContact;
    private String applicantId;

    public ApprovalRequest(String title, String approverId, String content, String applicantDepartment,
                           String applicantName, String applicantContact, String applicantId) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.approverId = approverId;
        this.createdAt = Instant.now();
        this.content = content;
        this.status = ApprovalStatus.PENDING;
        this.applicantDepartment = applicantDepartment;
        this.applicantName = applicantName;
        this.applicantContact = applicantContact;
        this.applicantId = applicantId;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getApproverId() {
        return approverId;
    }

    public void setApproverId(String approverId) {
        this.approverId = approverId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<String> getAttachmentIds() {
        return attachmentIds;
    }

    public ApprovalStatus getStatus() {
        return status;
    }

    public void setStatus(ApprovalStatus status) {
        this.status = status;
    }

    public String getApplicantDepartment() {
        return applicantDepartment;
    }

    public void setApplicantDepartment(String applicantDepartment) {
        this.applicantDepartment = applicantDepartment;
    }

    public String getApplicantName() {
        return applicantName;
    }

    public void setApplicantName(String applicantName) {
        this.applicantName = applicantName;
    }

    public String getApplicantContact() {
        return applicantContact;
    }

    public void setApplicantContact(String applicantContact) {
        this.applicantContact = applicantContact;
    }

    public String getApplicantId() {
        return applicantId;
    }
}
