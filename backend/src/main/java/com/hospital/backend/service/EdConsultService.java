package com.hospital.backend.service;

import com.hospital.backend.model.EdConsultRequest;

public interface EdConsultService {
    EdConsultRequest requestConsult(String visitId, String specialty, String reason, String actorId);
    EdConsultRequest acceptConsult(String consultId, String specialistId);
}
