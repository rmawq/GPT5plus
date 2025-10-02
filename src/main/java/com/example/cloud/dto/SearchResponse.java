package com.example.cloud.dto;

import java.util.List;

public record SearchResponse(List<FileNodeResponse> results) {
}
