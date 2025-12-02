package com.cardiff.comm.exception;

/**
 * Exception thrown when block creation fails during database operations
 */
public class BlockCreationException extends RuntimeException {
    public BlockCreationException(String message) {
        super(message);
    }

    public BlockCreationException(String message, Throwable cause) {
        super(message, cause);
    }
}