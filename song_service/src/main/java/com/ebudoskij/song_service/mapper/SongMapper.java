package com.ebudoskij.song_service.mapper;

import com.ebudoskij.song_service.dto.SongDto;
import com.ebudoskij.song_service.entity.Song;
import org.springframework.stereotype.Component;

@Component
public class SongMapper {

    public Song toEntity(SongDto dto) {
        return Song.builder()
                .id(dto.getId())
                .name(dto.getName())
                .artist(dto.getArtist())
                .album(dto.getAlbum())
                .duration(dto.getDuration())
                .year(dto.getYear())
                .build();
    }

    public SongDto toDto(Song entity) {
        return SongDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .artist(entity.getArtist())
                .album(entity.getAlbum())
                .duration(entity.getDuration())
                .year(entity.getYear())
                .build();
    }
}
