package com.hospital.backend.portal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.hospital.backend.model.portal.PortalMessageThread;
import com.hospital.backend.repository.portal.PortalMessageThreadRepository;
import com.hospital.backend.service.portal.PortalCommunicationRetentionService;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class PortalCommunicationRetentionServiceTest {

    @Test
    void blocksArchiveUnderLegalHold() {
        PortalMessageThreadRepository repo = mock(PortalMessageThreadRepository.class);
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));
        PortalCommunicationRetentionService service = new PortalCommunicationRetentionService(repo);

        assertThrows(IllegalStateException.class, () -> service.archiveThread("thr-1", true));

        when(repo.findById("thr-1")).thenReturn(Optional.of(PortalMessageThread.builder().id("thr-1").build()));
        assertEquals("ARCHIVED_RETAINED", service.archiveThread("thr-1", false).getStatus());
    }
}
