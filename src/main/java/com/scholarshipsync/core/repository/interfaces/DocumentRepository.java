package com.scholarshipsync.core.repository.interfaces;

import com.scholarshipsync.core.model.domain.SubmittedDocument;
import java.util.List;
public interface DocumentRepository { List<SubmittedDocument> findByApplicationId(String applicationId); void saveAll(String applicationId, List<SubmittedDocument> documents); void updateStatus(long documentId, String status); }
