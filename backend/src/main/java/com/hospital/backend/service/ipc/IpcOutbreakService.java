package com.hospital.backend.service.ipc;

import com.hospital.backend.model.ipc.IpcOutbreakInvestigation;
import com.hospital.backend.repository.ipc.IpcOutbreakInvestigationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IpcOutbreakService {

    private final IpcOutbreakInvestigationRepository repository;

    public IpcOutbreakInvestigation confirmOutbreak(String outbreakId, String ipcLeadId) {
        if (ipcLeadId == null || ipcLeadId.isBlank()) {
            throw new SecurityException("Authorized IPC lead is required to confirm outbreak");
        }
        IpcOutbreakInvestigation ob = repository.findById(outbreakId)
                .orElseThrow(() -> new IllegalArgumentException("Outbreak investigation not found"));
        ob.setStatus("CONFIRMED");
        ob.setConfirmedByIpcLeadId(ipcLeadId);
        return repository.save(ob);
    }
}
