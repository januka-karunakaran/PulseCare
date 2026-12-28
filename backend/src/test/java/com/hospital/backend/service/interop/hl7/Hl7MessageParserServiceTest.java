package com.hospital.backend.service.interop.hl7;

import com.hospital.backend.dto.interop.ParsedHl7Message;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Hl7MessageParserServiceTest {

    private final Hl7MessageParserService parser = new Hl7MessageParserService();

    @Test
    void parseAndValidate_acceptsValidOruR01() {
        String hl7 = "MSH|^~\\&|EXT_LIS|PARTNER_HOSP|PULSECARE|MAIN|202612281000||ORU^R01|MSG001|P|2.5.1\n"
                + "PID|1||PAT-EXT-1||PERERA^NIMAL\n"
                + "OBX|1|NM|718-7^Hemoglobin||13.8|g/dL";
        ParsedHl7Message parsed = parser.parseAndValidate(hl7);
        assertTrue(parsed.isValid());
        assertEquals("ORU^R01", parsed.getMessageType());
        assertEquals("MSG001", parsed.getMessageControlId());
        assertEquals("PAT-EXT-1", parsed.getPatientIdentifier());
    }

    @Test
    void parseAndValidate_rejectsUnsupportedProfile() {
        String hl7 = "MSH|^~\\&|APP|FAC|PULSECARE|MAIN|20261228||ZZZ^Z99|MSG002|P|2.5.1\nPID|1||PAT-1";
        ParsedHl7Message parsed = parser.parseAndValidate(hl7);
        assertFalse(parsed.isValid());
        assertFalse(parsed.getErrors().isEmpty());
    }
}
