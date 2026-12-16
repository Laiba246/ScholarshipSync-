package com.scholarshipsync.core.repository.interfaces;

import com.scholarshipsync.core.model.domain.EligibilityCriteria;
public interface EligibilityRepository { EligibilityCriteria findByScholarshipId(String scholarshipId); void save(String scholarshipId, EligibilityCriteria criteria); }
