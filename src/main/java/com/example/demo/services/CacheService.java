package com.example.demo.services;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class CacheService {

    private final ConcurrentMap<String, CacheEntry> cache = new ConcurrentHashMap<>();
    private static final long DEFAULT_TTL = 300000; // 5 minutos en milisegundos

    public void put(String key, ResponseEntity<String> response, long ttl) {
        long expirationTime = System.currentTimeMillis() + ttl;
        cache.put(key, new CacheEntry(response, expirationTime));
        System.out.println("Cached response for key: " + key);
    }

    public ResponseEntity<String> get(String key) {
        CacheEntry entry = cache.get(key);
        if (entry != null && !entry.isExpired()) {
            System.out.println("Cache HIT for key: " + key);
            return entry.getResponse();
        }

        if (entry != null && entry.isExpired()) {
            System.out.println("Cache EXPIRED for key: " + key);
            cache.remove(key);
        }

        System.out.println("Cache MISS for key: " + key);
        return null;
    }

    public void remove(String key) {
        cache.remove(key);
        System.out.println("Removed from cache: " + key);
    }

    public void clear() {
        cache.clear();
        System.out.println("Cache cleared");
    }

    // Clase interna para almacenar entradas de cache con expiración
    private static class CacheEntry {
        private final ResponseEntity<String> response;
        private final long expirationTime;

        public CacheEntry(ResponseEntity<String> response, long expirationTime) {
            this.response = response;
            this.expirationTime = expirationTime;
        }

        public ResponseEntity<String> getResponse() {
            return response;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expirationTime;
        }
    }
}
