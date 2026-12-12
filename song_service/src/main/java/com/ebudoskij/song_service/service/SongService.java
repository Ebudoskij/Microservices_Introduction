package com.ebudoskij.song_service.service;

import com.ebudoskij.song_service.dto.DeletedIdsResponse;
import com.ebudoskij.song_service.dto.SongDto;
import com.ebudoskij.song_service.dto.SongIdResponse;
import com.ebudoskij.song_service.entity.Song;
import com.ebudoskij.song_service.exception.InvalidRequestException;
import com.ebudoskij.song_service.exception.SongAlreadyExistsException;
import com.ebudoskij.song_service.exception.SongNotFoundException;
import com.ebudoskij.song_service.mapper.SongMapper;
import com.ebudoskij.song_service.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SongService {

    private static final int MAX_CSV_LENGTH = 200;

    private final SongRepository songRepository;
    private final SongMapper songMapper;

    @Transactional
    public SongIdResponse createSong(SongDto songDto) {
        if (songRepository.existsById(songDto.getId())) {
            throw new SongAlreadyExistsException(
                    "Metadata for resource ID=" + songDto.getId() + " already exists"
            );
        }
        Song saved = songRepository.save(songMapper.toEntity(songDto));
        return new SongIdResponse(saved.getId());
    }

    @Transactional(readOnly = true)
    public SongDto getSongById(String rawId) {
        Long id = parsePositiveId(rawId, "Invalid value '" + rawId + "' for ID. Must be a positive integer");
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new SongNotFoundException("Song metadata for ID=" + id + " not found"));
        return songMapper.toDto(song);
    }

    @Transactional
    public DeletedIdsResponse deleteSongs(String csvIds) {
        List<Long> ids = parseCsvIds(csvIds);
        List<Song> existingSongs = songRepository.findAllById(ids);
        List<Long> deletedIds = existingSongs.stream()
                .map(Song::getId)
                .toList();
        if (!deletedIds.isEmpty()) {
            songRepository.deleteAllByIdInBatch(deletedIds);
        }
        return new DeletedIdsResponse(deletedIds);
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
