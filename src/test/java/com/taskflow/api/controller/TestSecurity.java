package com.taskflow.api.controller;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.Filter;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Utilidades para que los tests pasen por la cadena de filtros de Spring Security real.
 */
final class TestSecurity {

    static final String USERNAME = "admin";
    static final String PASSWORD = "admin123";

    private TestSecurity() {
    }

    /** MockMvc con la seguridad activa y sin token. */
    static MockMvc securedMockMvc(WebApplicationContext context, Filter springSecurityFilterChain) {
        return MockMvcBuilders.webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .build();
    }

    /** Inicia sesión con el usuario de demostración y devuelve el JWT emitido. */
    static String obtainToken(MockMvc mockMvc) throws Exception {
        String response = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + USERNAME + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.token");
    }

    /** MockMvc con la seguridad activa que envía un token válido en todas las peticiones. */
    static MockMvc authenticatedMockMvc(WebApplicationContext context, Filter springSecurityFilterChain)
            throws Exception {
        String token = obtainToken(securedMockMvc(context, springSecurityFilterChain));
        return MockMvcBuilders.webAppContextSetup(context)
                .addFilters(springSecurityFilterChain)
                .defaultRequest(get("/").header("Authorization", "Bearer " + token))
                .build();
    }
}
