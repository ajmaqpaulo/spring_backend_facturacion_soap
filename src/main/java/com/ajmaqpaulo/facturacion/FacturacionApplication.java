package com.ajmaqpaulo.facturacion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

/**
 * Spring Security autoconfig is excluded because this app does NOT use HTTP
 * Basic / form login — authentication happens inside the SOAP envelope via
 * WS-Security UsernameToken, configured in WebServiceConfig.
 */
@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })
public class FacturacionApplication {
    public static void main(String[] args) {
        SpringApplication.run(FacturacionApplication.class, args);
    }
}
