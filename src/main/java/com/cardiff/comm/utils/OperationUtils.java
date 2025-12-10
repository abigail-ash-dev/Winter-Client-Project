package com.cardiff.comm.utils;

import com.cardiff.comm.exception.BlockCreationException;

import java.util.function.Supplier;

/**
 * Utility methods for executing operations with consistent error handling.
 */
public class OperationUtils {
    /**
     * Executes an operation and throws if it fails
     * @param operation       supplier returning true on success, false on failure
     * @param intendedPurpose description of what the operation does (for error message)
     * @throws BlockCreationException if operation returns false
     */
    public static void executeOrThrow(Supplier<Boolean> operation, String intendedPurpose) {
        if (!operation.get()) {
            throw new BlockCreationException("Failed to " + intendedPurpose);
        }
    }

    /**
     * Executes an operation only if value is not null or empty
     * @param value           value to check
     * @param operation       supplier returning true on success, false on failure
     * @param intendedPurpose description of what the operation does (for error message)
     * @throws BlockCreationException if operation returns false
     */
    public static void executeIfPresent(String value, Supplier<Boolean> operation, String intendedPurpose) {
        if (value != null && !value.isEmpty()) {
            executeOrThrow(operation, intendedPurpose);
        }
    }
}
