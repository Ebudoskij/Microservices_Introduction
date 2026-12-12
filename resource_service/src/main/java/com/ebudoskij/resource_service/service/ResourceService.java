package com.ebudoskij.resource_service.service;

import com.ebudoskij.resource_service.client.SongServiceClient;
import com.ebudoskij.resource_service.dto.DeletedIdsResponse;
import com.ebudoskij.resource_service.dto.ResourceIdResponse;
import com.ebudoskij.resource_service.dto.SongMetadataRequest;
import com.ebudoskij.resource_service.entity.Resource;
import com.ebudoskij.resource_service.exception.InvalidMp3Exception;
import com.ebudoskij.resource_service.exception.InvalidRequestException;
import com.ebudoskij.resource_service.exception.ResourceNotFoundException;
import com.ebudoskij.resource_service.repository.ResourceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private static final String AUDIO_MPEG = "audio/mpeg";
    private static final int MAX_CSV_LENGTH = 200;

    private final ResourceRepository resourceRepository;
    private final Mp3MetadataExtractor mp3MetadataExtractor;
    private final SongServiceClient songServiceClient;

    @Transactional
    public ResourceIdResponse uploadResource(byte[] audioData, String contentType) {
        validateContentType(contentType);
        SongMetadataRequest metadata = mp3MetadataExtractor.extract(audioData);
        Resource saved = resourceRepository.save(Resource.builder().data(audioData).build());
        songServiceClient.createSongMetadata(metadata.withId(saved.getId()));
        return new ResourceIdResponse(saved.getId());
    }

    @Transactional(readOnly = true)
    public byte[] getResourceById(String rawId) {
        Long id = parsePositiveId(rawId, "Invalid value '" + rawId + "' for ID. Must be a positive integer");
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource with ID=" + id + " not found"));
        return resource.getData();
    }

    @Transactional
    public DeletedIdsResponse deleteResources(String csvIds) {
        List<Long> ids = parseCsvIds(csvIds);
        List<Resource> existingResources = resourceRepository.findAllById(ids);
        List<Long> deletedIds = existingResources.stream()
                .map(Resource::getId)
                .toList();
        if (!deletedIds.isEmpty()) {
            resourceRepository.deleteAllByIdInBatch(deletedIds);
            songServiceClient.deleteSongMetadata(deletedIds);
        }
        return new DeletedIdsResponse(deletedIds);
    }

    private void validateContentType(String contentType) {
        String normalized = normalizeContentType(contentType);
        if (!AUDIO_MPEG.equalsIgnoreCase(normalized)) {
            throw new InvalidMp3Exception(
                    "Invalid file format: " + normalized + ". Only MP3 files are allowed"
            );
        }
    }

    private String normalizeContentType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return "unknown";
        }
        try {
            MediaType mediaType = MediaType.parseMediaType(contentType);
            return mediaType.getType() + "/" + mediaType.getSubtype();
        } catch (InvalidMediaTypeException ex) {
            return contentType.trim();
        }
    }

    private List<Long> parseCsvIds(String csvIds) {
        if (csvIds == null || csvIds.isBlank()) {
            throw new InvalidRequestException("CSV string cannot be empty");
        }
        if (csvIds.length() > MAX_CSV_LENGTH) {
            throw new InvalidRequestException(
                    "CSV string is too long: received " + csvIds.length() + " characters, maximum allowed is " + MAX_CSV_LENGTH
            );
        }
        String[] tokens = csvIds.split(",", -1);
        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (String token : tokens) {
            Long id = parsePositiveId(
                    token,
                    "Invalid ID format: '" + token + "'. Only positive integers are allowed"
            );
            uniqueIds.add(id);
        }
        return new ArrayList<>(uniqueIds);
    }

    private Long parsePositiveId(String rawValue, String errorMessage) {
        if (rawValue == null || !rawValue.matches("\\d+")) {
            throw new InvalidRequestException(errorMessage);
        }
        try {
            long value = Long.parseLong(rawValue);
            if (value <= 0) {
                throw new InvalidRequestException(errorMessage);
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new InvalidRequestException(errorMessage);
        }
    }
}
