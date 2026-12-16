package com.scholarshipsync.core.repository.interfaces;

import com.scholarshipsync.core.model.domain.Advertisement;
import java.util.List;
public interface AdvertisementRepository {
    List<Advertisement> findAll(); List<Advertisement> findPublished();
    Advertisement findByScholarshipId(String scholarshipId); void save(Advertisement advertisement);
}
