package com.example.astryx.controller;

import com.example.astryx.entity.Component;
import com.example.astryx.entity.PcBuild;
import com.example.astryx.repository.ComponentRepository;
import com.example.astryx.repository.PcBuildRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class ApiIntegrationTest {

    @Autowired WebApplicationContext context;
    @Autowired ComponentRepository componentRepository;
    @Autowired PcBuildRepository pcBuildRepository;

    MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
            .webAppContextSetup(context)
            .apply(springSecurity())
            .build();
    }

    @Test
    @DisplayName("POST /api/auth/register з дублікатом email повертає 400")
    void register_duplicateEmail_returns400() throws Exception {
        String json = """
            {"email":"dup_integration@example.com","password":"secret123",
             "firstName":"Test","lastName":"User"}
            """;

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
               .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
               .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /api/builds/{id}/add-component/{id} з несумісним сокетом повертає 400")
    void addComponent_incompatibleSocket_returns400() throws Exception {
        Component cpu = new Component();
        cpu.setName("AMD CPU IT"); cpu.setCategory("CPU"); cpu.setBrand("AMD");
        cpu.setPrice(BigDecimal.valueOf(1000)); cpu.setStockQuantity(1); cpu.setSocketType("AM5");
        cpu = componentRepository.save(cpu);

        Component mb = new Component();
        mb.setName("Intel MB IT"); mb.setCategory("MOTHERBOARD"); mb.setBrand("ASUS");
        mb.setPrice(BigDecimal.valueOf(500)); mb.setStockQuantity(1); mb.setSocketType("LGA1700");
        mb = componentRepository.save(mb);

        PcBuild build = pcBuildRepository.save(new PcBuild());
        Long buildId = build.getId();
        Long cpuId = cpu.getId();
        Long mbId = mb.getId();

        mockMvc.perform(post("/api/builds/{buildId}/add-component/{cpuId}", buildId, cpuId))
               .andExpect(status().isOk());

        mockMvc.perform(post("/api/builds/{buildId}/add-component/{mbId}", buildId, mbId))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("GET /api/admin/** без ролі ADMIN повертає 403")
    void adminEndpoint_withoutAdminRole_returns403() throws Exception {
        mockMvc.perform(get("/api/admin/stats")
                .with(user("user@test.com").roles("USER")))
               .andExpect(status().isForbidden());
    }
}
