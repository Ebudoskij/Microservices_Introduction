package com.ebudoskij.resource_service.client;

import com.ebudoskij.resource_service.dto.SongMetadataRequest;
import com.ebudoskij.resource_service.exception.InvalidMp3Exception;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class SongServiceClient {

    private final RestClient songServiceRestClient;

    public void createSongMetadata(SongMetadataRequest metadata) {
        try {
            songServiceRestClient.post()
                    .uri("/songs")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(metadata)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.BadRequest ex) {
            throw new InvalidMp3Exception("Invalid MP3 metadata: required tags are missing or invalid", ex);
        }
    }

    public void deleteSongMetadata(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        String csvIds = ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
        songServiceRestClient.delete()
                .uri(uriBuilder -> uriBuilder
                        .path("/songs")
                        .queryParam("id", csvIds)
                        .build())
                .retrieve()
                .toBodilessEntity();
    }
}
