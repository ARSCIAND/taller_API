package com.taskflow.api.controller;

import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Sesión 5.2: verificación de la política CORS con la cadena de filtros real.
 */
@SpringBootTest
class CorsTests {

    private static final String ALLOWED_ORIGIN = "http://localhost:3000";
    private static final String VITE_ORIGIN = "http://localhost:5173";
    private static final String FORBIDDEN_ORIGIN = "http://malicious-site.com";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    private Filter springSecurityFilterChain;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = TestSecurity.securedMockMvc(context, springSecurityFilterChain);
    }

    // Consigna 2: preflight desde un origen permitido, sin token JWT.
    @Test
    void preflightFromAllowedOriginReturns200WithCorsHeaders() throws Exception {
        mockMvc.perform(options("/api/v1/tasks")
                        .header("Origin", ALLOWED_ORIGIN)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Authorization, Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", ALLOWED_ORIGIN))
                .andExpect(header().string("Access-Control-Allow-Methods", containsString("POST")))
                .andExpect(header().string("Access-Control-Allow-Headers", containsString("Authorization")))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"))
                .andExpect(header().string("Access-Control-Max-Age", "3600"));
    }

    // Consigna 1: todos los orígenes del YAML se leen, no solo el primero.
    @Test
    void preflightFromSecondConfiguredOriginIsAllowed() throws Exception {
        mockMvc.perform(options("/api/v1/tasks")
                        .header("Origin", VITE_ORIGIN)
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", VITE_ORIGIN));
    }

    // Consigna 3: un origen no configurado no recibe Access-Control-Allow-Origin.
    @Test
    void preflightFromForbiddenOriginHasNoAllowOriginHeader() throws Exception {
        mockMvc.perform(options("/api/v1/tasks")
                        .header("Origin", FORBIDDEN_ORIGIN)
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    // Criterio: el frontend puede leer Authorization y Location en la respuesta real.
    @Test
    void authenticatedRequestFromAllowedOriginExposesHeaders() throws Exception {
        String token = TestSecurity.obtainToken(mockMvc);

        mockMvc.perform(get("/api/v1/tasks")
                        .header("Origin", ALLOWED_ORIGIN)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", ALLOWED_ORIGIN))
                .andExpect(header().string("Access-Control-Expose-Headers", containsString("Authorization")))
                .andExpect(header().string("Access-Control-Expose-Headers", containsString("Location")));
    }
}
