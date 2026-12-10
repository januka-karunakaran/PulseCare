package com.hospital.backend.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Phase15IntegratedSecurityGateTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sensitiveEndpointsRejectUnauthenticatedAndIncludeSecurityHeaders() throws Exception {
        String[] protectedPaths = {
                "/api/readiness/status",
                "/api/payroll/runs",
                "/api/finance/accounts",
                "/api/ehr/documents/sample"
        };

        for (String path : protectedPaths) {
            mockMvc.perform(get(path))
                    .andExpect(status().is4xxClientError())
                    .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                    .andExpect(header().string("X-Frame-Options", "DENY"));
        }
    }
}
