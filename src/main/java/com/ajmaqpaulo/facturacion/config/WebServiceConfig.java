package com.ajmaqpaulo.facturacion.config;

import com.ajmaqpaulo.facturacion.common.CorrelationIdInterceptor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.server.endpoint.interceptor.PayloadLoggingInterceptor;
import org.springframework.ws.soap.security.wss4j2.Wss4jSecurityInterceptor;
import org.springframework.ws.soap.security.wss4j2.callback.SimplePasswordValidationCallbackHandler;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema;
import org.apache.wss4j.dom.WSConstants;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Spring-WS wiring: enables SOAP, mounts the dispatcher at /ws/*, builds the
 * WSDL from the XSD at runtime, and registers EndpointInterceptors for
 * correlation id, payload validation, and WS-Security UsernameToken auth.
 *
 * WS-Security users are bound from `ws.security.users.*` in application.yml
 * via {@link WsSecurityProperties}.
 */
@EnableWs
@org.springframework.context.annotation.Configuration
@EnableConfigurationProperties(WebServiceConfig.WsSecurityProperties.class)
public class WebServiceConfig extends WsConfigurerAdapter {

    private final WsSecurityProperties security;

    public WebServiceConfig(WsSecurityProperties security) {
        this.security = security;
    }

    @ConfigurationProperties(prefix = "ws.security")
    public static class WsSecurityProperties {
        private Map<String, String> users = new HashMap<>();
        public Map<String, String> getUsers() { return users; }
        public void setUsers(Map<String, String> users) { this.users = users; }
    }

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(ApplicationContext ctx) {
        var servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(ctx);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }

    @Bean(name = "facturacion")
    public DefaultWsdl11Definition wsdl(XsdSchema schema) {
        var def = new DefaultWsdl11Definition();
        def.setPortTypeName("FacturacionPort");
        def.setLocationUri("/ws");
        def.setTargetNamespace("http://ajmaqpaulo.com/facturacion/schema");
        def.setSchema(schema);
        return def;
    }

    @Bean
    public XsdSchema schema() {
        return new SimpleXsdSchema(new ClassPathResource("schema/facturacion.xsd"));
    }

    @Bean
    public Wss4jSecurityInterceptor securityInterceptor() {
        var interceptor = new Wss4jSecurityInterceptor();
        interceptor.setValidationActions(WSConstants.USERNAME_TOKEN_LN);
        var handler = new SimplePasswordValidationCallbackHandler();
        var props = new Properties();
        security.getUsers().forEach(props::setProperty);
        handler.setUsers(props);
        interceptor.setValidationCallbackHandler(handler);
        return interceptor;
    }

    @Override
    public void addInterceptors(java.util.List<EndpointInterceptor> interceptors) {
        interceptors.add(securityInterceptor());
        interceptors.add(new CorrelationIdInterceptor());
        interceptors.add(new PayloadLoggingInterceptor());
    }
}
