package com.kaskita.exception;

/** Pelanggaran aturan bisnis atau input tidak valid (menjadi HTTP 400). */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
