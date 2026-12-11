package com.kaskita.exception;

/** Data tidak ditemukan (menjadi HTTP 404). */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
