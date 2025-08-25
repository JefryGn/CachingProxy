package com.example.demo.runner;

import com.example.demo.config.ProxyConfig;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ProxyCommandLineRunner implements CommandLineRunner {


    private final ProxyConfig proxyConfig;

    public ProxyCommandLineRunner(ProxyConfig proxyConfig) {
        this.proxyConfig = proxyConfig;
    }

    @Override
    public void run(String... args) throws Exception {

        // Procesar argumentos de línea de comandos
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--port":
                    if (i + 1 < args.length) {
                        proxyConfig.setPort(Integer.parseInt(args[i + 1]));
                    }
                    break;
                case "--origin":
                    if (i + 1 < args.length) {
                        proxyConfig.setOrigin(args[i + 1]);
                    }
                    break;
            }
        }


    // Validar configuración
        if (proxyConfig.getPort() == 0 || proxyConfig.getOrigin() == null) {
        System.out.println("Usage: caching-proxy --port <number> --origin <url>");
        System.exit(1);
    }

        System.out.println("Proxy configured:");
        System.out.println("Port: " + proxyConfig.getPort());
        System.out.println("Origin: " + proxyConfig.getOrigin());

        System.out.println("Proxy server will start on port: " + proxyConfig.getPort());
        System.out.println("Proxy server starting on port: " + proxyConfig.getPort());
    }
}


