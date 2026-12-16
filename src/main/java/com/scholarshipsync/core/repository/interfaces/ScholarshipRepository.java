package com.scholarshipsync.core.repository.interfaces;

import com.scholarshipsync.core.model.domain.Scholarship;
import java.util.List;
public interface ScholarshipRepository {
    List<Scholarship> findAll(); Scholarship findById(String id);
    void save(Scholarship scholarship); void delete(String id);
    boolean existsByTitle(String title, String exceptId);
}
