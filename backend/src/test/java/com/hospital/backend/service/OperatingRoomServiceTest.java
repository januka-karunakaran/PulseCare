package com.hospital.backend.service;

import com.hospital.backend.dto.or.CreateOperatingRoomRequest;
import com.hospital.backend.enums.OperatingRoomStatus;
import com.hospital.backend.model.OperatingRoom;
import com.hospital.backend.repository.OperatingRoomRepository;
import com.hospital.backend.service.impl.OperatingRoomServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OperatingRoomServiceTest {

    @Mock
    private OperatingRoomRepository operatingRoomRepository;

    @InjectMocks
    private OperatingRoomServiceImpl operatingRoomService;

    @Test
    void createRoom_rejectsDuplicateRoomCodeInSite() {
        CreateOperatingRoomRequest req = new CreateOperatingRoomRequest();
        req.setSiteId("MAIN");
        req.setRoomCode("OR-01");
        req.setName("Theatre 1");
        req.setStatus(OperatingRoomStatus.AVAILABLE);

        when(operatingRoomRepository.existsBySiteIdAndRoomCode("MAIN", "OR-01")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> operatingRoomService.createRoom(req, "admin"));
        verify(operatingRoomRepository, never()).save(any());
    }

    @Test
    void isRoomBookable_returnsFalseWhenMaintenance() {
        OperatingRoom room = OperatingRoom.builder()
                .id("r1")
                .siteId("MAIN")
                .roomCode("OR-02")
                .status(OperatingRoomStatus.MAINTENANCE)
                .build();
        when(operatingRoomRepository.findById("r1")).thenReturn(Optional.of(room));

        assertFalse(operatingRoomService.isRoomBookable("r1"));
    }

    @Test
    void updateStatus_persistsNewStatus() {
        OperatingRoom room = OperatingRoom.builder()
                .id("r1")
                .siteId("MAIN")
                .roomCode("OR-01")
                .status(OperatingRoomStatus.AVAILABLE)
                .build();
        when(operatingRoomRepository.findById("r1")).thenReturn(Optional.of(room));
        when(operatingRoomRepository.save(any(OperatingRoom.class))).thenAnswer(inv -> inv.getArgument(0));

        OperatingRoom updated = operatingRoomService.updateStatus("r1", OperatingRoomStatus.OUT_OF_SERVICE, "admin1");
        assertEquals(OperatingRoomStatus.OUT_OF_SERVICE, updated.getStatus());
        assertEquals("admin1", updated.getUpdatedBy());
    }
}
