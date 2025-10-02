package com.example.cloud.controller;

import com.example.cloud.domain.RecycleItem;
import com.example.cloud.domain.UserProfile;
import com.example.cloud.service.AuthFacade;
import com.example.cloud.service.RecycleBinService;
import com.example.cloud.service.SpaceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recycle")
public class RecycleController {
    private final RecycleBinService recycleBinService;
    private final SpaceService spaceService;
    private final AuthFacade authFacade;

    public RecycleController(RecycleBinService recycleBinService, SpaceService spaceService, AuthFacade authFacade) {
        this.recycleBinService = recycleBinService;
        this.spaceService = spaceService;
        this.authFacade = authFacade;
    }

    @GetMapping
    public ResponseEntity<List<RecycleItem>> list(@RequestHeader("X-Auth-Token") String token) {
        UserProfile profile = authFacade.requireUser(token);
        return ResponseEntity.ok(recycleBinService.list(profile.getId()));
    }

    @PostMapping("/{fileId}/restore")
    public ResponseEntity<Void> restore(@RequestHeader("X-Auth-Token") String token,
                                        @PathVariable String fileId) {
        UserProfile profile = authFacade.requireUser(token);
        recycleBinService.find(profile.getId(), fileId)
                .ifPresent(item -> {
                    spaceService.restoreNode(item.getSnapshot());
                    recycleBinService.remove(profile.getId(), fileId);
                });
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(@RequestHeader("X-Auth-Token") String token) {
        UserProfile profile = authFacade.requireUser(token);
        recycleBinService.clear(profile.getId());
        return ResponseEntity.noContent().build();
    }
}
