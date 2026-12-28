package com.hospital.backend.service.interop.hl7;

import com.hospital.backend.dto.interop.ParsedHl7Message;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Service
public class Hl7MessageParserService {

    private static final Set<String> SUPPORTED_PROFILES = Set.of("ADT^A01", "ORM^O01", "ORU^R01");

    public ParsedHl7Message parseAndValidate(String rawMessage) {
        List<String> errors = new ArrayList<>();
        if (rawMessage == null || rawMessage.isBlank()) {
            return ParsedHl7Message.builder().valid(false).errors(List.of("HL7 payload is empty")).build();
        }
        List<String> lines = Arrays.stream(rawMessage.split("\\r?\\n"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        if (lines.isEmpty() || !lines.get(0).startsWith("MSH|")) {
            return ParsedHl7Message.builder().valid(false).errors(List.of("Message must start with MSH| segment")).build();
        }

        String[] msh = lines.get(0).split("\\|", -1);
        String sendingApp = msh.length > 2 ? msh[2] : "";
        String sendingFac = msh.length > 3 ? msh[3] : "";
        String msgType = msh.length > 8 ? msh[8] : "";
        String controlId = msh.length > 9 ? msh[9] : "";
        String version = msh.length > 11 ? msh[11] : "";

        if (controlId.isBlank()) errors.add("MSH-10 (Message Control ID) is required");
        if (!SUPPORTED_PROFILES.contains(msgType)) errors.add("Unsupported HL7 message profile: " + msgType);

        String pidId = null;
        List<String> segNames = new ArrayList<>();
        for (String line : lines) {
            String[] fields = line.split("\\|", -1);
            segNames.add(fields[0]);
            if ("PID".equals(fields[0]) && fields.length > 3) {
                pidId = fields[3];
            }
        }
        if (!segNames.contains("PID")) {
            errors.add("PID segment is required for clinical HL7 messages");
        }

        return ParsedHl7Message.builder()
                .valid(errors.isEmpty())
                .sendingApplication(sendingApp)
                .sendingFacility(sendingFac)
                .messageType(msgType)
                .messageControlId(controlId)
                .hl7Version(version)
                .patientIdentifier(pidId)
                .segments(segNames)
                .errors(errors)
                .build();
    }
}
