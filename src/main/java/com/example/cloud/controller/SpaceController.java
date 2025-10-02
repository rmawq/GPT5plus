package com.example.cloud.controller;

import com.example.cloud.domain.FileNode;
import com.example.cloud.domain.SharePermission;
import com.example.cloud.domain.ShareTarget;
import com.example.cloud.domain.SpaceType;
import com.example.cloud.domain.UserProfile;
import com.example.cloud.dto.CopyNodeRequest;
import com.example.cloud.dto.CreateFolderRequest;
import com.example.cloud.dto.FileNodeResponse;
import com.example.cloud.dto.MoveNodeRequest;
import com.example.cloud.dto.RenameNodeRequest;
import com.example.cloud.dto.ShareFolderRequest;
import com.example.cloud.dto.UploadFileRequest;
import com.example.cloud.service.AuthFacade;
import com.example.cloud.service.DepartmentService;
import com.example.cloud.service.SpaceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/spaces")
public class SpaceController {
    private final SpaceService spaceService;
    private final AuthFacade authFacade;
    private final DepartmentService departmentService;

    public SpaceController(SpaceService spaceService, AuthFacade authFacade, DepartmentService departmentService) {
        this.spaceService = spaceService;
        this.authFacade = authFacade;
        this.departmentService = departmentService;
    }

    @PostMapping("/folders")
    public ResponseEntity<FileNodeResponse> createFolder(@RequestHeader("X-Auth-Token") String token,
                                                         @Valid @RequestBody CreateFolderRequest request) {
        UserProfile profile = authFacade.requireUser(token);
        FileNode node = spaceService.createFolder(profile.getId(), request.getName(), request.getSpaceType(),
                request.getSpaceId(), request.getParentId());
        return ResponseEntity.ok(FileNodeResponse.from(node));
    }

    @PostMapping("/files")
    public ResponseEntity<FileNodeResponse> uploadFile(@RequestHeader("X-Auth-Token") String token,
                                                       @Valid @RequestBody UploadFileRequest request) {
        UserProfile profile = authFacade.requireUser(token);
        FileNode node = spaceService.uploadFile(profile.getId(), request.getName(), request.getSpaceType(),
                request.getSpaceId(), request.getParentId(), request.getSize());
        return ResponseEntity.ok(FileNodeResponse.from(node));
    }

    @GetMapping("/{spaceType}/{spaceId}")
    public ResponseEntity<List<FileNodeResponse>> list(@RequestHeader("X-Auth-Token") String token,
                                                       @PathVariable SpaceType spaceType,
                                                       @PathVariable String spaceId) {
        authFacade.requireUser(token);
        List<FileNodeResponse> nodes = spaceService.listSpace(spaceType, spaceId).stream()
                .map(FileNodeResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(nodes);
    }

    @GetMapping("/shared")
    public ResponseEntity<List<FileNodeResponse>> listShared(@RequestHeader("X-Auth-Token") String token) {
        UserProfile profile = authFacade.requireUser(token);
        List<String> departments = departmentService.allDepartments().stream()
                .filter(dept -> dept.getMemberIds().contains(profile.getId()))
                .map(dept -> dept.getId())
                .collect(Collectors.toList());
        if (profile.getDepartmentId() != null) {
            departments.add(profile.getDepartmentId());
        }
        List<FileNodeResponse> nodes = spaceService.listSharedWithUser(profile.getId(), departments).stream()
                .map(FileNodeResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(nodes);
    }

    @PutMapping("/{fileId}/share")
    public ResponseEntity<FileNodeResponse> updateShare(@RequestHeader("X-Auth-Token") String token,
                                                        @PathVariable String fileId,
                                                        @Valid @RequestBody ShareFolderRequest request) {
        authFacade.requireUser(token);
        SharePermission permission = new SharePermission(
                request.getAllowDownload(),
                request.getAllowUpload(),
                request.getAllowModify(),
                request.getAllowMutualView(),
                request.getOpen() != null && request.getOpen()
        );
        ShareTarget target = new ShareTarget();
        target.setShareToAll(Boolean.TRUE.equals(request.getShareToAll()));
        target.getUserIds().addAll(request.getUserIds());
        target.getDepartmentIds().addAll(request.getDepartmentIds());
        spaceService.updateShare(fileId, permission, target);
        return spaceService.findById(fileId)
                .map(FileNodeResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<Void> delete(@RequestHeader("X-Auth-Token") String token, @PathVariable String fileId) {
        UserProfile profile = authFacade.requireUser(token);
        spaceService.deleteNode(profile.getId(), fileId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{fileId}/rename")
    public ResponseEntity<Void> rename(@RequestHeader("X-Auth-Token") String token,
                                       @PathVariable String fileId,
                                       @Valid @RequestBody RenameNodeRequest request) {
        authFacade.requireUser(token);
        spaceService.renameNode(fileId, request.getName());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{fileId}/move")
    public ResponseEntity<Void> move(@RequestHeader("X-Auth-Token") String token,
                                     @PathVariable String fileId,
                                     @Valid @RequestBody MoveNodeRequest request) {
        authFacade.requireUser(token);
        spaceService.moveNode(fileId, request.getTargetParentId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{fileId}/copy")
    public ResponseEntity<FileNodeResponse> copy(@RequestHeader("X-Auth-Token") String token,
                                                 @PathVariable String fileId,
                                                 @Valid @RequestBody CopyNodeRequest request) {
        UserProfile profile = authFacade.requireUser(token);
        FileNode copy = spaceService.copyNode(fileId, profile.getId(), request.getTargetParentId());
        return ResponseEntity.ok(FileNodeResponse.from(copy));
    }
}
