package com.sembunly.vype.modules.auth.service;

public record AuthMailEvent(Type type, String email, String token) {
    public enum Type { VERIFY_EMAIL, RESET_PASSWORD }
}
