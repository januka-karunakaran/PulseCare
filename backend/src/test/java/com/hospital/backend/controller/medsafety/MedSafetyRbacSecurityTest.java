package com.hospital.backend.controller.medsafety;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MedSafetyRbacSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "PATIENT")
    void patientCannotAccessRestrictedMedicationSafetyEndpoints() throws Exception {
        mockMvc.perform(get("/api/medication-safety/profile/pat-1")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/medication-safety/alerts")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/medication-safety/audit/patient/pat-1")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/medication-safety/reconciliation/patient/pat-1")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "DOCTOR")
    void doctorCannotPerformPharmacistReview() throws Exception {
        mockMvc.perform(post("/api/medication-safety/alerts/a-1/pharmacist-review")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notes\":\"Attempted doctor pharmacist-review\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "PHARMACIST")
    void pharmacistCannotPerformPrescriberAcknowledgeOrOverride() throws Exception {
        mockMvc.perform(post("/api/medication-safety/alerts/a-1/prescriber-acknowledge")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"Continue\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/medication-safety/alerts/a-1/override")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Pharmacist override attempt\"}"))
                .andExpect(status().isForbidden());
    }
}
