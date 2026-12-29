package com.enjoyiot.eiot.component.udp.parser.uwb;

import com.enjoyiot.eiot.component.udp.DTO.UWBForwardedDataStatusOneDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UWBStatusOneProcessorTest {

    @Test
    void extendedTagKeepsStatusInPropertyReport() {
        UWBForwardedDataStatusOneDTO tag = parse(
                "status1: 86,TAG,123456,2026-01-15 10:30:01.500,85%,1,2,-5,0,02,TAG-A,HW-100-A,3.2.10");

        assertEquals("02", tag.getSos());
        assertEquals("02", tag.toMap().get("sos"));
        assertEquals("TAG-A", tag.getName());
        assertEquals("HW-100-A", tag.getHwv());
        assertEquals("3.2.10", tag.getFwv());
    }

    @Test
    void shortTagKeepsStatusWithoutDeviceInfo() {
        UWBForwardedDataStatusOneDTO tag = parse(
                "status1: 64,TAG,123456,2026-01-15 10:30:01.500,85%,1,2,-5,0,01");

        assertEquals("01", tag.getSos());
        assertNull(tag.getName());
    }

    @Test
    void basicTagEndsAfterVelocity() {
        UWBForwardedDataStatusOneDTO tag = parse(
                "status1: 61,TAG,123456,2026-01-15 10:30:01.500,85%,1,2,-5,0");

        assertEquals("2,-5,0", tag.getVelo());
        assertNull(tag.getSos());
    }

    private static UWBForwardedDataStatusOneDTO parse(String message) {
        return (UWBForwardedDataStatusOneDTO) UWBMessageParserFactory.parse(message);
    }
}
