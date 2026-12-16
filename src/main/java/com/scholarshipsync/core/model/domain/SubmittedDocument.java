
package com.scholarshipsync.core.model.domain;

/**
 * A file a student attached to an application,
 * together with its verification status.
 */
public class SubmittedDocument {

    public static final String PENDING = "Pending";
    public static final String VERIFIED = "Verified";
    public static final String INVALID = "Invalid";

    private final String type;
    private final String fileName;
    private final String storagePath;
    private String status;

    // Existing constructor for compatibility
    public SubmittedDocument(String type, String fileName, String status) {
        this(type, fileName, null, status);
    }

    // Constructor including file location
    public SubmittedDocument(String type, String fileName,
                             String storagePath, String status) {
        this.type = type;
        this.fileName = fileName;
        this.storagePath = storagePath;
        this.status = status;
    }

    public String getType() {
        return type;
    }

    public String getFileName() {
        return fileName;
    }

    public String getStoragePath() {
        return storagePath;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
