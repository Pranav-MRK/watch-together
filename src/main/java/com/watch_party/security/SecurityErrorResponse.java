package com.watch_party.security;

public record SecurityErrorResponse(
        int status,
        String error,
        String message,
        String path,
        String timestamp
) {
}
