package com.kaskita.exception;

import com.kaskita.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;

/** Mengubah semua error menjadi JSON {status, message, timestamp} yang konsisten. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ErrorResponse isi(HttpStatus status, String pesan) {
        return new ErrorResponse(status.value(), pesan, LocalDateTime.now());
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse bisnis(BusinessException ex) {
        return isi(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse tidakDitemukan(ResourceNotFoundException ex) {
        return isi(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse formatSalah(HttpMessageNotReadableException ex) {
        return isi(HttpStatus.BAD_REQUEST, "Format data tidak valid. Periksa kembali isian Anda.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse parameterSalah(MethodArgumentTypeMismatchException ex) {
        return isi(HttpStatus.BAD_REQUEST, "Parameter permintaan tidak valid.");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse endpointTidakAda(NoResourceFoundException ex) {
        return isi(HttpStatus.NOT_FOUND, "Alamat yang diminta tidak ditemukan.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponse dilarang(AccessDeniedException ex) {
        return isi(HttpStatus.FORBIDDEN, "Anda tidak punya izin untuk aksi ini.");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse umum(Exception ex) {
        log.error("Kesalahan tak terduga", ex);
        return isi(HttpStatus.INTERNAL_SERVER_ERROR, "Terjadi kesalahan pada server. Coba lagi nanti.");
    }
}
