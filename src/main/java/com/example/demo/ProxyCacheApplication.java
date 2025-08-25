package com.example.demo;


import com.example.demo.config.ProxyConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ProxyConfig.class)
public class ProxyCacheApplication {
	public static void main(String[] args) {
		SpringApplication.run(ProxyCacheApplication.class, args);
	}


}
