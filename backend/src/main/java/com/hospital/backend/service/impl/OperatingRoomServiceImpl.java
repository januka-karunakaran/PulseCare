package com.hospital.backend.service.impl;

import com.hospital.backend.dto.or.CreateOperatingRoomRequest;
import com.hospital.backend.enums.OperatingRoomStatus;
import com.hospital.backend.model.OperatingRoom;
import com.hospital.backend.repository.OperatingRoomRepository;
import com.hospital.backend.service.OperatingRoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collections;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperatingRoomServiceImpl implements OperatingRoomService {

    private final OperatingRoomRepository operatingRoomRepository;

    @Override
    public OperatingRoom createRoom(CreateOperatingRoomRequest request, String actorUsername) {
        if (operatingRoomRepository.existsBySiteIdAndRoomCode(request.getSiteId(), request.getRoomCode())) {
            throw new IllegalArgumentException("Operating room code already exists in site: " + request.getRoomCode());
        }
        OperatingRoom room = OperatingRoom.builder()
                .siteId(request.getSiteId())
                .roomCode(request.getRoomCode())
                .name(request.getName())
                .department(request.getDepartment())
                .capabilities(request.getCapabilities() != null ? request.getCapabilities() : Collections.emptyList())
                .equipmentCategories(request.getEquipmentCategories() != null ? request.getEquipmentCategories() : Collections.emptyList())
                .status(request.getStatus())
                .turnoverMinutesPolicy(request.getTurnoverMinutesPolicy())
                .effectiveFrom(request.getEffectiveFrom() != null ? request.getEffectiveFrom() : Instant.now())
                .effectiveTo(request.getEffectiveTo())
                .updatedBy(actorUsername)
                .build();
        OperatingRoom saved = operatingRoomRepository.save(room);
        log.info("Operating room created: siteId={} roomCode={} status={} by={}",
                saved.getSiteId(), saved.getRoomCode(), saved.getStatus(), actorUsername);
        return saved;
    }

    @Override
    public OperatingRoom updateStatus(String roomId, OperatingRoomStatus status, String actorUsername) {
        OperatingRoom room = getRoom(roomId);
        room.setStatus(status);
        room.setUpdatedBy(actorUsername);
        OperatingRoom saved = operatingRoomRepository.save(room);
        log.info("Operating room status updated: id={} status={} by={}", saved.getId(), saved.getStatus(), actorUsername);
        return saved;
    }

    @Override
    public OperatingRoom getRoom(String roomId) {
        return operatingRoomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Operating room not found: " + roomId));
    }

    @Override
    public Page<OperatingRoom> listRooms(String siteId, OperatingRoomStatus status, Pageable pageable) {
        if (siteId != null && !siteId.isBlank()) {
            return operatingRoomRepository.findBySiteId(siteId, pageable);
        }
        if (status != null) {
            return operatingRoomRepository.findByStatus(status, pageable);
        }
        return operatingRoomRepository.findAll(pageable);
    }

    @Override
    public boolean isRoomBookable(String roomId) {
        OperatingRoom room = getRoom(roomId);
        return room.getStatus() == OperatingRoomStatus.AVAILABLE;
    }
}
