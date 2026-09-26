package com.university.dormitory.module.file.vo;

import java.time.OffsetDateTime;

public record FileMetadataVO(String id, String originalName, String mimeType, long sizeBytes,
                             String resourceType, String resourceId, OffsetDateTime createdAt) {}
