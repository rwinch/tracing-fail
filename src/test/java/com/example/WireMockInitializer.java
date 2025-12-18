package com.example;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.ContextClosedEvent;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.common.ConsoleNotifier;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;

/**
 * This class is responsible for starting/stopping wiremock, register the wiremock bean
 * and applying needed stub properties.
 */
public class WireMockInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final Logger logger = LoggerFactory.getLogger(WireMockInitializer.class);

    private static final boolean VERBOSE_LOGGING = false;

    @Override
    public void initialize(ConfigurableApplicationContext configurableApplicationContext) {
        var wireMockServer = new WireMockServer(new WireMockConfiguration()
            .dynamicPort()
            .notifier(new ConsoleNotifier(VERBOSE_LOGGING)));
        wireMockServer.start();

        configurableApplicationContext
            .getBeanFactory()
            .registerSingleton("wireMockServer", wireMockServer);

        configurableApplicationContext.addApplicationListener(applicationEvent -> {
            if (applicationEvent instanceof ContextClosedEvent) {
                logger.info("Stopping wiremock upon context closed");
                wireMockServer.stop();
            }
        });

        TestPropertyValues
            .of(Map.of(
                "spring.security.oauth2.resourceserver.jwt.issuer-uri",
                "http://127.0.0.1:" + wireMockServer.port() + "/token/internal-service/anonymous",
                "spring.security.oauth2.resourceserver.jwt.jwk-set-uri",
                "http://127.0.0.1:" + wireMockServer.port() + "/token/internal-service/anonymous/jwks"
            ))
            .applyTo(configurableApplicationContext);
    }
}
