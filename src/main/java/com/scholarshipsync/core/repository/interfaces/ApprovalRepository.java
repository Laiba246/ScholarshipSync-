package com.scholarshipsync.core.repository.interfaces;

public interface ApprovalRepository { boolean existsForStudent(String studentId); void save(String applicationId, String studentId, String scholarshipId, String approvedBy); }
