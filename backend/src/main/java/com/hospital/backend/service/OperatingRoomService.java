package com.hospital.backend.service;

import com.hospital.backend.dto.or.CreateOperatingRoomRequest;
import com.hospital.backend.enums.OperatingRoomStatus;
import com.hospital.backend.model.OperatingRoom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface OperatingRoomService {
    OperatingRoom createRoom(CreateOperatingRoomRequest request, String actorUsername);
    OperatingRoom updateStatus(String roomId, OperatingRoomStatus status, String actorUsername);
    OperatingRoom getRoom(String roomId);
    Page<OperatingRoom> listRooms(String siteId, OperatingRoomStatus status, Pageable pageable);
    boolean isRoomBookable(String roomId);
}
