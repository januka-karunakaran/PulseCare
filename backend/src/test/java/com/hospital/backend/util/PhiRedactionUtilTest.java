package com.hospital.backend.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PhiRedactionUtilTest {

    @Test
    void testRedactEmailAndPhone() {
        String raw = "Patient john.doe@example.com contacted at +94 771 234 5678 regarding lab results.";
        String redacted = PhiRedactionUtil.redact(raw);
        assertThat(redacted).doesNotContain("john.doe@example.com");
        assertThat(redacted).doesNotContain("234 5678");
        assertThat(redacted).contains("[REDACTED_EMAIL]");
        assertThat(redacted).contains("[REDACTED_PHONE]");
    }
}
