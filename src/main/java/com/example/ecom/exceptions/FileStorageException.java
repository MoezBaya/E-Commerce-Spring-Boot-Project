package com.example.ecom.exceptions;

/**
 * Exception personnalisée pour gérer les erreurs liées au stockage de fichiers.
 */
public class FileStorageException extends RuntimeException {

    public FileStorageException(String message) {
        super(message);
    }

    public FileStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
