package com.example.demo.component;

import com.example.demo.config.ProxyConfig;
import com.example.demo.services.CacheService;
import com.example.demo.services.HttpForwardingService;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
public class ProxyFilter implements Filter {

    private final HttpForwardingService forwardingService;
    private final CacheService cacheService;
    private final ProxyConfig proxyConfig;

    public ProxyFilter(HttpForwardingService forwardingService,
                       CacheService cacheService,
                       ProxyConfig proxyConfig) {
        this.forwardingService = forwardingService;
        this.cacheService = cacheService;
        this.proxyConfig = proxyConfig;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response,
                         FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // Si es una solicitud de administración, pasar al siguiente filtro
        if (httpRequest.getRequestURI().startsWith("/actuator") ||
                httpRequest.getRequestURI().startsWith("/error")) {
            chain.doFilter(request, response);
            return;
        }

        try {
            // 1. Construir la URL destino y clave de cache
            String targetUrl = buildTargetUrl(httpRequest);
            String cacheKey = generateCacheKey(httpRequest);

            System.out.println("Processing request - Cache Key: " + cacheKey);

            // 2. Verificar si tenemos una respuesta en cache
            ResponseEntity<String> cachedResponse = cacheService.get(cacheKey);
            if (cachedResponse != null) {
                System.out.println("Serving from CACHE");
                copyResponse(cachedResponse, httpResponse);
                return;
            }

            System.out.println("Forwarding to origin: " + targetUrl);

            // 3. Copiar los headers de la solicitud original
            HttpHeaders headers = copyHeaders(httpRequest);

            // 4. Obtener el cuerpo de la solicitud si existe
            String requestBody = getRequestBody(httpRequest);

            // 5. Reenviar la solicitud al servidor origen
            ResponseEntity<String> originResponse = forwardingService.forwardRequest(
                    targetUrl,
                    HttpMethod.valueOf(httpRequest.getMethod()),
                    headers,
                    requestBody
            );

            // 6. Almacenar en cache (solo para GET exitosos)
            if (httpRequest.getMethod().equalsIgnoreCase("GET") &&
                    originResponse.getStatusCode().is2xxSuccessful()) {
                cacheService.put(cacheKey, originResponse, 300000); // 5 minutos
            }

            // 7. Copiar la respuesta al cliente
            copyResponse(originResponse, httpResponse);

        } catch (Exception e) {
            e.printStackTrace();
            httpResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            httpResponse.getWriter().write("Proxy error: " + e.getMessage());
        }
    }

    private String generateCacheKey(HttpServletRequest request) {
        // Clave única basada en método + URL + query parameters
        String method = request.getMethod();
        String url = request.getRequestURI();
        String query = request.getQueryString();

        return method + ":" + url + (query != null ? "?" + query : "");
    }

    private String buildTargetUrl(HttpServletRequest request) {
        String path = request.getRequestURI();
        String query = request.getQueryString();

        return UriComponentsBuilder.fromHttpUrl(proxyConfig.getOrigin())
                .path(path)
                .query(query)
                .toUriString();
    }

    private HttpHeaders copyHeaders(HttpServletRequest request) {
        HttpHeaders headers = new HttpHeaders();
        request.getHeaderNames().asIterator()
                .forEachRemaining(headerName ->
                        headers.add(headerName, request.getHeader(headerName)));
        return headers;
    }

    private String getRequestBody(HttpServletRequest request) throws IOException {
        return request.getReader().lines()
                .reduce("", (accumulator, actual) -> accumulator + actual);
    }

    private void copyResponse(ResponseEntity<String> originResponse,
                              HttpServletResponse clientResponse) throws IOException {
        // Copiar status code
        clientResponse.setStatus(originResponse.getStatusCode().value());

        // Copiar headers
        originResponse.getHeaders().forEach((name, values) ->
                values.forEach(value -> clientResponse.addHeader(name, value)));

        // Copiar body
        if (originResponse.getBody() != null) {
            clientResponse.getWriter().write(originResponse.getBody());
        }
    }
}
