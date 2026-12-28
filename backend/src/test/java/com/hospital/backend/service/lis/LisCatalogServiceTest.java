package com.hospital.backend.service.lis;

import com.hospital.backend.dto.lab.CreateLabTestRequest;
import com.hospital.backend.dto.lab.UpdateLabTestRequest;
import com.hospital.backend.enums.Role;
import com.hospital.backend.enums.lis.LisDepartment;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.LabTestDefinition;
import com.hospital.backend.model.User;
import com.hospital.backend.model.lis.LabTestCatalogHistory;
import com.hospital.backend.repository.LabTestDefinitionRepository;
import com.hospital.backend.repository.lis.LabTestCatalogHistoryRepository;
import com.hospital.backend.security.AuthorizationService;
import org.junit.jupiter.api.BeforeEach;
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
class LisCatalogServiceTest {

    @Mock
    private LabTestDefinitionRepository testDefinitionRepository;
    @Mock
    private LabTestCatalogHistoryRepository historyRepository;
    @Mock
    private AuthorizationService authz;

    @InjectMocks
    private LisCatalogService catalogService;

    private User adminUser;

    @BeforeEach
    void setUp() {
        adminUser = User.builder().id("admin-1").email("admin@hospital.test").role(Role.ADMIN).build();
    }

    @Test
    void createTest_recordsHistoryAndUppercasesCode() {
        when(authz.getCurrentUser()).thenReturn(adminUser);
        when(testDefinitionRepository.existsByTestCode("CBC01")).thenReturn(false);
        when(testDefinitionRepository.save(any(LabTestDefinition.class))).thenAnswer(inv -> {
            LabTestDefinition d = inv.getArgument(0);
            d.setId("test-1");
            return d;
        });

        LabTestDefinition created = catalogService.createTest(CreateLabTestRequest.builder()
                .testCode("cbc01")
                .testName("Complete Blood Count")
                .category("Hematology")
                .specimenType("EDTA Whole Blood")
                .department(LisDepartment.HEMATOLOGY)
                .requiresQc(true)
                .build());

        assertEquals("CBC01", created.getTestCode());
        assertTrue(created.isActive());
        assertTrue(created.isRequiresQc());
        verify(historyRepository).save(argThat((LabTestCatalogHistory h) ->
                "CREATED".equals(h.getAction()) && "CBC01".equals(h.getTestCode())));
    }

    @Test
    void createTest_rejectsDuplicateCode() {
        when(testDefinitionRepository.existsByTestCode("CBC01")).thenReturn(true);
        assertThrows(BadRequestException.class, () -> catalogService.createTest(CreateLabTestRequest.builder()
                .testCode("CBC01")
                .testName("Complete Blood Count")
                .category("Hematology")
                .specimenType("EDTA")
                .build()));
    }

    @Test
    void deactivateAndActivate_preservesHistory() {
        when(authz.getCurrentUser()).thenReturn(adminUser);
        LabTestDefinition existing = LabTestDefinition.builder()
                .id("test-1").testCode("CBC01").testName("CBC").active(true).build();
        when(testDefinitionRepository.findById("test-1")).thenReturn(Optional.of(existing));
        when(testDefinitionRepository.save(any(LabTestDefinition.class))).thenAnswer(inv -> inv.getArgument(0));

        LabTestDefinition deactivated = catalogService.setTestActive("test-1", false);
        assertFalse(deactivated.isActive());

        LabTestDefinition updated = catalogService.updateTest("test-1", UpdateLabTestRequest.builder()
                .expectedTurnaroundMinutes(45)
                .build());
        assertEquals(45, updated.getExpectedTurnaroundMinutes());
        verify(historyRepository, times(2)).save(any(LabTestCatalogHistory.class));
    }
}
