package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalMessageThread;
import com.hospital.backend.repository.portal.PortalMessageThreadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalCommunicationRetentionService {

    private final PortalMessageThreadRepository threadRepository;

    public PortalMessageThread archiveThread(String threadId, boolean legalHoldActive) {
        if (legalHoldActive) {
            throw new IllegalStateException("Cannot archive or purge thread under active legal hold");
        }
        PortalMessageThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new IllegalArgumentException("Thread not found"));
        thread.setStatus("ARCHIVED_RETAINED");
        return threadRepository.save(thread);
    }
}
