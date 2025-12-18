package com.example;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.urlMatching;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.extension.responsetemplating.ResponseTemplateTransformer;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    useMainMethod = SpringBootTest.UseMainMethod.ALWAYS
)
@ContextConfiguration(initializers = {WireMockInitializer.class})
@AutoConfigureWebTestClient
class MyControllerTest {

    @LocalServerPort
    int serverPort;
    @Autowired
    WireMockServer wireMockServer;
    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    String issuerUri;
    static JwtJwk jwtJwk;
    static WebTestClient webClient;

    @BeforeEach
    void setUp() {

        jwtJwk = JwtJwk.of(issuerUri);

        webClient = WebTestClient.bindToServer()
            .baseUrl("http://localhost:" + serverPort)
            .build();
    }

    @Test
    void name() {
        mockFetchJwksStubMapper(jwtJwk.jwkSet());

        webClient.get().uri("/v1/hello-world")
            .header(HttpHeaders.AUTHORIZATION, jwtJwk.jwtBuilder().iss(issuerUri).asBearerToken())
            .exchange()
            .expectStatus()
            .isOk();
    }

    protected void mockFetchJwksStubMapper(String responseBody) {
        wireMockServer.stubFor(WireMock.get(urlMatching("/token/internal-service/anonymous/jwks"))
            .willReturn(aResponse().withHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .withBody(responseBody)
                .withTransformers(ResponseTemplateTransformer.NAME)));
    }

}