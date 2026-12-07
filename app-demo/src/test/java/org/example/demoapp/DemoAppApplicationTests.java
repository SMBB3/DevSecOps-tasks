package org.example.demoapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DemoAppApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void contextLoads() {
    }

    @Test
    void helloEndpointReturnsMessage() {
        String response = restTemplate.getForObject(
                "http://localhost:" + port + "/hello", String.class);
        assertThat(response).isEqualTo("Hello from CI/CD!");
    }

    @Test
    void healthEndpointReturnsOk() {
        String response = restTemplate.getForObject(
                "http://localhost:" + port + "/health", String.class);
        assertThat(response).isEqualTo("OK");
    }
}
