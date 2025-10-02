package com.example.cloud.service;

import com.example.cloud.domain.FileNode;
import com.example.cloud.domain.RecycleItem;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class RecycleBinService {
    private final Map<String, List<RecycleItem>> recycleItems = new HashMap<>();

    public void addItem(String ownerId, FileNode snapshot) {
        recycleItems.computeIfAbsent(ownerId, key -> new ArrayList<>()).add(new RecycleItem(snapshot.getId(), ownerId, snapshot));
    }

    public List<RecycleItem> list(String ownerId) {
        return recycleItems.getOrDefault(ownerId, List.of());
    }

    public Optional<RecycleItem> find(String ownerId, String fileId) {
        return recycleItems.getOrDefault(ownerId, List.of()).stream()
                .filter(item -> item.getFileId().equals(fileId))
                .findFirst();
    }

    public void remove(String ownerId, String fileId) {
        List<RecycleItem> items = recycleItems.get(ownerId);
        if (items != null) {
            items.removeIf(item -> item.getFileId().equals(fileId));
        }
    }

    public void clear(String ownerId) {
        recycleItems.remove(ownerId);
    }
}
