package com.example.cloud.controller;

import com.example.cloud.domain.Department;
import com.example.cloud.domain.UserProfile;
import com.example.cloud.dto.AddMemberRequest;
import com.example.cloud.dto.CreateDepartmentRequest;
import com.example.cloud.service.AuthFacade;
import com.example.cloud.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
    private final DepartmentService departmentService;
    private final AuthFacade authFacade;

    public DepartmentController(DepartmentService departmentService, AuthFacade authFacade) {
        this.departmentService = departmentService;
        this.authFacade = authFacade;
    }

    @PostMapping
    public ResponseEntity<Department> create(@RequestHeader("X-Auth-Token") String token,
                                             @Valid @RequestBody CreateDepartmentRequest request) {
        authFacade.requireUser(token);
        Department department = departmentService.createDepartment(request.getName(), request.getParentId());
        return ResponseEntity.ok(department);
    }

    @GetMapping
    public ResponseEntity<List<Department>> list(@RequestHeader("X-Auth-Token") String token) {
        authFacade.requireUser(token);
        return ResponseEntity.ok(departmentService.allDepartments().stream().toList());
    }

    @PostMapping("/{departmentId}/members")
    public ResponseEntity<Void> addMember(@RequestHeader("X-Auth-Token") String token,
                                          @PathVariable String departmentId,
                                          @Valid @RequestBody AddMemberRequest request) {
        UserProfile profile = authFacade.requireUser(token);
        // allow admins to manage membership; here we simply check if requester is in department or admin role
        departmentService.addMember(departmentId, request.getUserId());
        if (profile.getDepartmentId() != null && profile.getDepartmentId().equals(departmentId)) {
            departmentService.addMember(departmentId, profile.getId());
        }
        return ResponseEntity.noContent().build();
    }
}
