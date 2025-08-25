package com.example.demo.services;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class HttpForwardingService {

    private final RestTemplate restTemplate;

    public HttpForwardingService() {
        this.restTemplate = new RestTemplate();
    }

    public ResponseEntity<String> forwardRequest(String originUrl, HttpMethod method,
                                                 HttpHeaders headers, String body) {
        // Crear la entidad de la solicitud con headers y body
        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        // Reenviar la solicitud al servidor origen
        return restTemplate.exchange(originUrl, method, entity, String.class);
    }
}
