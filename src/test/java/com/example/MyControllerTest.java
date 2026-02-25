package com.example;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    useMainMethod = SpringBootTest.UseMainMethod.ALWAYS
)
@AutoConfigureWebTestClient
class MyControllerTest {

    @Autowired
    WebTestClient webClient;

    @Test
    void webClientCreateFails() {
        webClient.get()
            .uri("/webclient/create")
            .exchange()
            .expectStatus()
            .isOk();
    }

    @Test
    void webClientBean() {
        webClient.get()
            .uri("/webclient/bean")
            .exchange()
            .expectStatus()
            .isOk();
    }

    @Test
    void remoteWorks() {
        webClient.get().uri("/remote")
                .exchange()
                .expectStatus()
                .isOk();
    }
}