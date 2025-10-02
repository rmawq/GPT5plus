package com.example.cloud.service;

import com.example.cloud.domain.ApprovalRequest;
import com.example.cloud.domain.ApprovalStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class ApprovalService {
    private final Map<String, ApprovalRequest> approvals = new ConcurrentHashMap<>();

    public ApprovalRequest create(ApprovalRequest request) {
        approvals.put(request.getId(), request);
        return request;
    }

    public Optional<ApprovalRequest> findById(String id) {
        return Optional.ofNullable(approvals.get(id));
    }

    public List<ApprovalRequest> listPending(String approverId) {
        return approvals.values().stream()
                .filter(request -> request.getApproverId().equals(approverId))
                .filter(request -> request.getStatus() == ApprovalStatus.PENDING)
                .collect(Collectors.toList());
    }

    public void updateStatus(String id, ApprovalStatus status, String nextApproverId) {
        ApprovalRequest request = approvals.get(id);
        if (request != null) {
            request.setStatus(status);
            if (nextApproverId != null && !nextApproverId.isBlank()) {
                request.setApproverId(nextApproverId);
                if (status == ApprovalStatus.APPROVED) {
                    request.setStatus(ApprovalStatus.PENDING);
                }
            }
        }
    }

    public List<ApprovalRequest> listAll() {
        return List.copyOf(approvals.values());
    }
}
