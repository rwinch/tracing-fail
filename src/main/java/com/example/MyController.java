package com.example;

import reactor.core.publisher.Mono;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;

@RestController
public class MyController {

    static final String BASE_URL = "baseUrl";

    private final WebClient web;

    MyController(WebClient.Builder web) {
        this.web = web.build();
    }

    @GetMapping("/webclient/bean")
    public Mono<String> webClientBean(@ModelAttribute(BASE_URL) String baseUrl) {
        String url = baseUrl + "/remote";
        return this.web
                .get()
                .uri(url)
                .retrieve().bodyToMono(String.class)
                .map(r -> url + " = " + r);
    }

    @GetMapping("/webclient/create")
    public Mono<String> webClientCreate(@ModelAttribute(BASE_URL) String baseUrl) {
        String url = baseUrl + "/remote";
        return WebClient.create()
            .get()
            .uri(url)
            .retrieve().bodyToMono(String.class)
            .map(r -> url + " = " + r);
    }

    @GetMapping("/remote")
    public String toCall() {
        return "remote call";
    }

    @ModelAttribute("baseUrl")
    String baseUrl(ServerWebExchange exchange) {
        return "http://localhost:" + exchange.getRequest().getURI().getPort();
    }

}

