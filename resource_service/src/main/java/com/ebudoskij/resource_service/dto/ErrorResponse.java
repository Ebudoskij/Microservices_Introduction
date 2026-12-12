package com.ebudoskij.resource_service.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        String errorMessage,
        Map<String, String> details,
        String errorCode
) {
    public ErrorResponse(String errorMessage, String errorCode) {
        this(errorMessage, null, errorCode);
    }
}
