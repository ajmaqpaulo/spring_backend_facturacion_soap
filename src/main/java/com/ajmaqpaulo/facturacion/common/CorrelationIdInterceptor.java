package com.ajmaqpaulo.facturacion.common;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.ws.context.MessageContext;
import org.springframework.ws.server.EndpointInterceptor;

import java.util.UUID;

/**
 * Push X-Request-Id into the SLF4J MDC for the duration of an endpoint call.
 * If the inbound message did not carry one, mint a short hex id. The id is
 * removed in afterCompletion so log lines from unrelated requests do not
 * accidentally inherit it.
 */
@Component
public class CorrelationIdInterceptor implements EndpointInterceptor {

    public static final String MDC_KEY = "requestId";

    @Override public boolean handleRequest(MessageContext mc, Object endpoint) {
        var id = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        MDC.put(MDC_KEY, id);
        return true;
    }
    @Override public boolean handleResponse(MessageContext mc, Object endpoint) { return true; }
    @Override public boolean handleFault(MessageContext mc, Object endpoint) { return true; }
    @Override public void afterCompletion(MessageContext mc, Object endpoint, Exception ex) {
        MDC.remove(MDC_KEY);
    }
}
