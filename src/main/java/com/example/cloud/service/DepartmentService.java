package com.example.cloud.service;

import com.example.cloud.domain.Department;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DepartmentService {
    private final Map<String, Department> departments = new ConcurrentHashMap<>();

    public Department createDepartment(String name, String parentId) {
        Department department = new Department(name, parentId);
        departments.put(department.getId(), department);
        return department;
    }

    public Optional<Department> findById(String id) {
        return Optional.ofNullable(departments.get(id));
    }

    public Collection<Department> allDepartments() {
        return departments.values();
    }

    public void addMember(String departmentId, String userId) {
        Department department = departments.get(departmentId);
        if (department != null) {
            department.getMemberIds().add(userId);
        }
    }
}
