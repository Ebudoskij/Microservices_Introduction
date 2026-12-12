package com.ebudoskij.resource_service.service;

import com.ebudoskij.resource_service.dto.SongMetadataRequest;
import com.ebudoskij.resource_service.exception.InvalidMp3Exception;
import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.mp3.Mp3Parser;
import org.apache.tika.sax.BodyContentHandler;
import org.springframework.stereotype.Component;
import org.xml.sax.SAXException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

@Component
public class Mp3MetadataExtractor {

    private static final String AUDIO_MPEG = "audio/mpeg";
    private final Tika tika = new Tika();
    private final Mp3Parser mp3Parser = new Mp3Parser();

    public SongMetadataRequest extract(Long resourceId, byte[] audioData) {
        if (audioData == null || audioData.length == 0) {
            throw new InvalidMp3Exception("Invalid MP3 file: audio data is empty");
        }

        String detectedType = tika.detect(audioData);
        if (!AUDIO_MPEG.equalsIgnoreCase(detectedType)) {
            throw new InvalidMp3Exception(
                    "Invalid file format: " + detectedType + ". Only MP3 files are allowed"
            );
        }

        Metadata metadata = parseMetadata(audioData);
        return SongMetadataRequest.builder()
                .id(resourceId)
                .name(firstNonNull(metadata.get("dc:title"), metadata.get("title")))
                .artist(firstNonNull(metadata.get("xmpDM:artist"), metadata.get("dc:creator")))
                .album(metadata.get("xmpDM:album"))
                .duration(formatDuration(metadata.get("xmpDM:duration")))
                .year(firstNonNull(metadata.get("xmpDM:releaseDate"), metadata.get("dc:date")))
                .build();
    }

    private Metadata parseMetadata(byte[] audioData) {
        BodyContentHandler handler = new BodyContentHandler();
        Metadata metadata = new Metadata();
        ParseContext parseContext = new ParseContext();
        try (InputStream stream = new ByteArrayInputStream(audioData)) {
            mp3Parser.parse(stream, handler, metadata, parseContext);
            return metadata;
        } catch (IOException | SAXException | TikaException ex) {
            throw new InvalidMp3Exception("Failed to parse MP3 metadata", ex);
        }
    }

    private String formatDuration(String rawDuration) {
        if (rawDuration == null || rawDuration.isBlank()) {
            return null;
        }
        try {
            long totalSeconds = Math.round(Double.parseDouble(rawDuration));
            if (totalSeconds < 0) {
                return null;
            }
            long minutes = totalSeconds / 60;
            long seconds = totalSeconds % 60;
            return String.format("%02d:%02d", minutes, seconds);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String firstNonNull(String first, String second) {
        return first != null ? first : second;
    }
}
