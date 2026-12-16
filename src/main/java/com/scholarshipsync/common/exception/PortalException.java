package com.scholarshipsync.common.exception;

/**
 * Thrown when an external scholarship portal cannot be reached.
 */
public class PortalException extends Exception {
    public PortalException(String message) {
        super(message);
    }
}
