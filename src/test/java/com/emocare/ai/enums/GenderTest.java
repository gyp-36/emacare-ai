package com.emocare.ai.enums;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GenderTest {

    @Test
    void fromCode_returnsEnumForValidCodes() {
        assertEquals(Gender.UNDEFINED, Gender.fromCode(0));
        assertEquals(Gender.MALE, Gender.fromCode(1));
        assertEquals(Gender.FEMALE, Gender.fromCode(2));
    }

    @Test
    void fromCode_returnsNullForNullInput() {
        assertNull(Gender.fromCode(null));
    }

    @Test
    void fromCode_throwsForInvalidCode() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> Gender.fromCode(99)
        );
        assertTrue(ex.getMessage().contains("99"));
    }

    @Test
    void jsonSerializeAndDeserialize_usesNumericCode() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(Gender.MALE);
        assertEquals("1", json);

        Gender parsed = mapper.readValue("2", Gender.class);
        assertEquals(Gender.FEMALE, parsed);
    }
}