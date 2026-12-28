package com.hospital.backend.service.medsafety;

import com.hospital.backend.model.medsafety.MedicationIdentity;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class MedicationIdentityNormalizer {

    public MedicationIdentity normalize(MedicationIdentity input) {
        if (input == null) {
            return MedicationIdentity.builder().normalizedKey("UNKNOWN").build();
        }
        String generic = clean(input.getGenericName());
        String strength = clean(input.getStrength());
        String form = clean(input.getForm());
        String key = (generic + "|" + strength + "|" + form).replaceAll("\\s+", "_");
        input.setNormalizedKey(key);
        return input;
    }

    public String normalizeGenericName(String name) {
        return clean(name);
    }

    private String clean(String v) {
        return v == null ? "" : v.trim().toUpperCase(Locale.ROOT);
    }
}
