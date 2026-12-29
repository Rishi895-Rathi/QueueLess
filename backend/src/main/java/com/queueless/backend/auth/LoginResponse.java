package com.queueless.backend.auth;

public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds) {
}