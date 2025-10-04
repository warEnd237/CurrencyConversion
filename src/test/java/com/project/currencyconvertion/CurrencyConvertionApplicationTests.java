package com.project.currencyconvertion;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "external.api.exchange-rate.base-url=http://localhost:8080",
        "external.api.exchange-rate.timeout=5000"
})
class CurrencyConvertionApplicationTests {

    @Test
    void contextLoads() {
        // This test verifies that the Spring application context loads successfully
    }

}
