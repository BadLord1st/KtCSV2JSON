package com.badwolf.rps;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class RpsApplicationTest {
    @Test
    void failsFastInHeadlessEnvironment() {
        String previous = System.getProperty("java.awt.headless");
        System.setProperty("java.awt.headless", "true");
        try {
            assertThrows(IllegalStateException.class, () -> RpsApplication.main(new String[0]));
        } finally {
            if (previous == null) {
                System.clearProperty("java.awt.headless");
            } else {
                System.setProperty("java.awt.headless", previous);
            }
        }
    }
}
