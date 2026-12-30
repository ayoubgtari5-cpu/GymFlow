package com.gymflow.programmeservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"spring.cloud.config.enabled=false", "gymflow.security.enabled=false",
        "eureka.client.enabled=false"})
class ProgrammesApplicationTests {

    @Test
    void contextLoads() {
    }

}
