package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalMessageThread;
import com.hospital.backend.repository.portal.PortalMessageThreadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalStaffInboxService {

    private final PortalMessageThreadRepository threadRepository;

    public PortalMessageThread assignThread(String threadId, String staffFacilityId, String targetDepartment) {
        PortalMessageThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new IllegalArgumentException("Thread not found"));
        if (!thread.getFacilityId().equals(staffFacilityId)) {
            throw new SecurityException("Cross-facility thread routing is denied");
        }
        thread.setDepartment(targetDepartment);
        return threadRepository.save(thread);
    }
}
