package com.scholarshipsync.core.repository.interfaces;
import com.scholarshipsync.core.model.domain.Student;
public interface StudentRepository { Student findByRegistrationNumber(String registrationNumber); }
