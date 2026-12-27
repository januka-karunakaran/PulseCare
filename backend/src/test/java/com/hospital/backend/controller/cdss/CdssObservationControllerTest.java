package com.hospital.backend.controller.cdss;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CdssObservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "PATIENT")
    void patientRoleCannotQueryCdssObservationsDirectly() throws Exception {
        mockMvc.perform(get("/api/cdss/observations/patient/pat-1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void doctorRoleCanQueryPatientObservations() throws Exception {
        mockMvc.perform(get("/api/cdss/observations/patient/pat-1"))
                .andExpect(status().isOk());
    }
}
