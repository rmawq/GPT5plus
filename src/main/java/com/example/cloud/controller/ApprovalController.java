package com.example.cloud.controller;

import com.example.cloud.domain.ApprovalRequest;
import com.example.cloud.domain.ApprovalStatus;
import com.example.cloud.domain.UserProfile;
import com.example.cloud.dto.ApprovalDecisionRequest;
import com.example.cloud.dto.CreateApprovalRequest;
import com.example.cloud.service.ApprovalService;
import com.example.cloud.service.AuthFacade;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {
    private final ApprovalService approvalService;
    private final AuthFacade authFacade;

    public ApprovalController(ApprovalService approvalService, AuthFacade authFacade) {
        this.approvalService = approvalService;
        this.authFacade = authFacade;
    }

    @PostMapping
    public ResponseEntity<ApprovalRequest> create(@RequestHeader("X-Auth-Token") String token,
                                                  @Valid @RequestBody CreateApprovalRequest request) {
        UserProfile profile = authFacade.requireUser(token);
        ApprovalRequest approval = new ApprovalRequest(
                request.getTitle(),
                request.getApproverId(),
                request.getContent(),
                request.getApplicantDepartment(),
                request.getApplicantName() != null ? request.getApplicantName() : profile.getName(),
                request.getApplicantContact(),
                profile.getId()
        );
        approval.getAttachmentIds().addAll(request.getAttachmentIds());
        approvalService.create(approval);
        return ResponseEntity.ok(approval);
    }

    @GetMapping("/pending")
    public ResponseEntity<List<ApprovalRequest>> pending(@RequestHeader("X-Auth-Token") String token) {
        UserProfile profile = authFacade.requireUser(token);
        return ResponseEntity.ok(approvalService.listPending(profile.getId()));
    }

    @PostMapping("/{approvalId}/decision")
    public ResponseEntity<Void> decide(@RequestHeader("X-Auth-Token") String token,
                                       @PathVariable String approvalId,
                                       @Valid @RequestBody ApprovalDecisionRequest request) {
        authFacade.requireUser(token);
        ApprovalStatus status = request.getStatus();
        approvalService.updateStatus(approvalId, status, request.getNextApproverId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<ApprovalRequest>> listAll(@RequestHeader("X-Auth-Token") String token) {
        authFacade.requireUser(token);
        return ResponseEntity.ok(approvalService.listAll());
    }
}
