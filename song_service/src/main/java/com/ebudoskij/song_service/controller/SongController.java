package com.ebudoskij.song_service.controller;

import com.ebudoskij.song_service.dto.DeletedIdsResponse;
import com.ebudoskij.song_service.dto.SongDto;
import com.ebudoskij.song_service.dto.SongIdResponse;
import com.ebudoskij.song_service.service.SongService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/songs")
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;

    @PostMapping
    public ResponseEntity<SongIdResponse> createSong(@Valid @RequestBody SongDto songDto) {
        return ResponseEntity.ok(songService.createSong(songDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongDto> getSongById(@PathVariable String id) {
        return ResponseEntity.ok(songService.getSongById(id));
    }

    @DeleteMapping
    public ResponseEntity<DeletedIdsResponse> deleteSongs(@RequestParam("id") String ids) {
        return ResponseEntity.ok(songService.deleteSongs(ids));
    }
}
