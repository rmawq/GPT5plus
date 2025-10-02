package com.example.cloud.controller;

import com.example.cloud.domain.SecurityQuestion;
import com.example.cloud.domain.UserProfile;
import com.example.cloud.dto.ChangePasswordRequest;
import com.example.cloud.dto.SecurityQuestionRequest;
import com.example.cloud.dto.UpdateProfileRequest;
import com.example.cloud.dto.UserProfileResponse;
import com.example.cloud.service.AuthFacade;
import com.example.cloud.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final AuthFacade authFacade;

    public UserController(UserService userService, AuthFacade authFacade) {
        this.userService = userService;
        this.authFacade = authFacade;
    }

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> me(@RequestHeader("X-Auth-Token") String token) {
        UserProfile profile = authFacade.requireUser(token);
        return ResponseEntity.ok(UserProfileResponse.from(profile));
    }

    @PutMapping("/me")
    public ResponseEntity<UserProfileResponse> updateProfile(@RequestHeader("X-Auth-Token") String token,
                                                             @Valid @RequestBody UpdateProfileRequest request) {
        UserProfile profile = authFacade.requireUser(token);
        UserProfile updated = userService.updateProfile(
                profile.getId(),
                request.getName(),
                request.getPhone(),
                request.getEmployeeNo(),
                request.getGender(),
                request.getEmail(),
                request.getAge(),
                request.getTitle(),
                request.getDepartmentId()
        );
        return ResponseEntity.ok(UserProfileResponse.from(updated));
    }

    @PostMapping("/me/password")
    public ResponseEntity<Void> changePassword(@RequestHeader("X-Auth-Token") String token,
                                               @Valid @RequestBody ChangePasswordRequest request) {
        UserProfile profile = authFacade.requireUser(token);
        userService.changePassword(profile.getId(), request.getOldPassword(), request.getNewPassword());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/me/security-questions")
    public ResponseEntity<Void> updateSecurityQuestions(@RequestHeader("X-Auth-Token") String token,
                                                        @Valid @RequestBody List<SecurityQuestionRequest> requests) {
        UserProfile profile = authFacade.requireUser(token);
        List<SecurityQuestion> questions = requests.stream()
                .map(req -> new SecurityQuestion(req.getQuestion(), req.getAnswer()))
                .collect(Collectors.toList());
        userService.updateSecurityQuestions(profile.getId(), questions);
        return ResponseEntity.noContent().build();
    }
}
