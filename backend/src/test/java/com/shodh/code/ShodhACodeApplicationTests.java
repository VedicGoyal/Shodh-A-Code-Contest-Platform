package com.shodh.code;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class ShodhACodeApplicationTests {

    @Test
    void contextLoads() {
        // Ensures Spring context can start with default configuration.
    }
}
