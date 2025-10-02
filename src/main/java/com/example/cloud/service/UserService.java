package com.example.cloud.service;

import com.example.cloud.domain.SecurityQuestion;
import com.example.cloud.domain.UserProfile;
import com.example.cloud.domain.UserRole;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UserService {
    private final Map<String, UserProfile> usersById = new ConcurrentHashMap<>();
    private final Map<String, UserProfile> usersByUsername = new ConcurrentHashMap<>();

    public UserProfile register(String username, String password, UserRole role) {
        if (usersByUsername.containsKey(username)) {
            throw new IllegalArgumentException("username already exists");
        }
        UserProfile profile = new UserProfile(username, password, role);
        usersById.put(profile.getId(), profile);
        usersByUsername.put(username, profile);
        return profile;
    }

    public Optional<UserProfile> login(String username, String password) {
        UserProfile profile = usersByUsername.get(username);
        if (profile == null) {
            return Optional.empty();
        }
        if (!profile.isActive()) {
            return Optional.empty();
        }
        if (!profile.getPassword().equals(password)) {
            return Optional.empty();
        }
        return Optional.of(profile);
    }

    public Optional<UserProfile> findById(String id) {
        return Optional.ofNullable(usersById.get(id));
    }

    public Optional<UserProfile> findByUsername(String username) {
        return Optional.ofNullable(usersByUsername.get(username));
    }

    public void activateUser(String userId) {
        UserProfile profile = usersById.get(userId);
        if (profile != null) {
            profile.setActive(true);
            profile.touch();
        }
    }

    public UserProfile updateProfile(String userId, String name, String phone, String employeeNo,
                                     String gender, String email, Integer age, String title, String departmentId) {
        UserProfile profile = requireUser(userId);
        profile.setName(name);
        profile.setPhone(phone);
        profile.setEmployeeNo(employeeNo);
        profile.setGender(gender);
        profile.setEmail(email);
        profile.setAge(age);
        profile.setTitle(title);
        profile.setDepartmentId(departmentId);
        profile.touch();
        return profile;
    }

    public void changePassword(String userId, String oldPassword, String newPassword) {
        UserProfile profile = requireUser(userId);
        if (!profile.getPassword().equals(oldPassword)) {
            throw new IllegalArgumentException("old password not match");
        }
        profile.setPassword(newPassword);
        profile.touch();
    }

    public void updateSecurityQuestions(String userId, List<SecurityQuestion> questions) {
        UserProfile profile = requireUser(userId);
        profile.getSecurityQuestions().clear();
        profile.getSecurityQuestions().addAll(questions);
        profile.touch();
    }

    public Collection<UserProfile> allUsers() {
        return usersById.values();
    }

    private UserProfile requireUser(String userId) {
        UserProfile profile = usersById.get(userId);
        if (profile == null) {
            throw new IllegalArgumentException("user not found");
        }
        return profile;
    }
}
