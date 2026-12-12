package com.ebudoskij.resource_service.controller;

import com.ebudoskij.resource_service.dto.DeletedIdsResponse;
import com.ebudoskij.resource_service.dto.ResourceIdResponse;
import com.ebudoskij.resource_service.service.ResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/resources")
@RequiredArgsConstructor
public class ResourceController {

    private static final MediaType AUDIO_MPEG = MediaType.parseMediaType("audio/mpeg");

    private final ResourceService resourceService;

    @PostMapping
    public ResponseEntity<ResourceIdResponse> uploadResource(
            @RequestBody(required = false) byte[] audioData,
            @RequestHeader(value = HttpHeaders.CONTENT_TYPE, required = false) String contentType
    ) {
        return ResponseEntity.ok(resourceService.uploadResource(audioData, contentType));
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> getResourceById(@PathVariable String id) {
        byte[] audioData = resourceService.getResourceById(id);
        return ResponseEntity.ok()
                .contentType(AUDIO_MPEG)
                .contentLength(audioData.length)
                .body(audioData);
    }

    @DeleteMapping
    public ResponseEntity<DeletedIdsResponse> deleteResources(@RequestParam("id") String ids) {
        return ResponseEntity.ok(resourceService.deleteResources(ids));
    }
}
