package com.scholarshipsync.core.repository.interfaces;

public interface ImportLogRepository { void record(String portalName, String importedBy, int received, int added, int updated, int skipped, String status, String message); }
