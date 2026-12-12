package com.ebudoskij.resource_service.dto;

import lombok.Builder;

@Builder
public record SongMetadataRequest(
        Long id,
        String name,
        String artist,
        String album,
        String duration,
        String year
) {
}
