package com.scholarshipsync.core.repository.interfaces;
import com.scholarshipsync.core.model.domain.Staff;
public interface StaffRepository { Staff findByStaffId(String staffId); }
