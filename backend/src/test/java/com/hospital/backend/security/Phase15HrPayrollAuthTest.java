package com.hospital.backend.security;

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
class Phase15HrPayrollAuthTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(roles = "PATIENT")
    void patientCannotAccessPayrollOrFinanceEndpoints() throws Exception {
        mockMvc.perform(get("/api/payroll/runs"))
                .andExpect(status().is4xxClientError());
        mockMvc.perform(get("/api/finance/accounts"))
                .andExpect(status().is4xxClientError());
    }
}
