package com.example.astryx.controller;

import com.example.astryx.dto.ComponentRequest;
import com.example.astryx.entity.Component;
import com.example.astryx.repository.ComponentRepository;
import com.example.astryx.repository.OrderRepository;
import com.example.astryx.repository.PcBuildRepository;
import com.example.astryx.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminControllerTest {

    @Mock ComponentRepository componentRepository;
    @Mock OrderRepository     orderRepository;
    @Mock UserRepository      userRepository;
    @Mock PcBuildRepository   pcBuildRepository;

    @InjectMocks
    AdminController controller;

    private Component sample() {
        Component c = new Component();
        c.setId(1L); c.setName("Intel Core i5"); c.setCategory("CPU");
        c.setBrand("Intel"); c.setPrice(BigDecimal.valueOf(8500)); c.setStockQuantity(10);
        return c;
    }

    private ComponentRequest sampleRequest() {
        ComponentRequest r = new ComponentRequest();
        r.setName("Intel Core i5"); r.setCategory("CPU");
        r.setBrand("Intel"); r.setPrice(BigDecimal.valueOf(8500)); r.setStockQuantity(10);
        return r;
    }

    @Test
    @DisplayName("allComponents — повертає всі компоненти")
    void allComponents_returnsAll() {
        when(componentRepository.findAll()).thenReturn(List.of(sample(), sample()));
        assertThat(controller.allComponents()).hasSize(2);
    }

    @Test
    @DisplayName("createComponent — валідні дані — 200 OK")
    void createComponent_validData_returns200() {
        when(componentRepository.save(any())).thenReturn(sample());
        var response = controller.createComponent(sampleRequest());
        assertThat(response.getStatusCode().value()).isEqualTo(200);
    }

    @Test
    @DisplayName("createComponent — порожня назва — 400 Bad Request")
    void createComponent_blankName_returns400() {
        ComponentRequest body = sampleRequest();
        body.setName("");
        var response = controller.createComponent(body);
        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }

    @Test
    @DisplayName("createComponent — нульова ціна — 400 Bad Request")
    void createComponent_zeroPrice_returns400() {
        ComponentRequest body = sampleRequest();
        body.setPrice(BigDecimal.ZERO);
        var response = controller.createComponent(body);
        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }

    @Test
    @DisplayName("deleteComponent — існуючий — 200 з id")
    void deleteComponent_existing_returns200() {
        when(componentRepository.existsById(1L)).thenReturn(true);
        when(pcBuildRepository.findAll()).thenReturn(List.of());
        doNothing().when(componentRepository).deleteById(1L);

        var response = controller.deleteComponent(1L);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(((Map<?,?>) response.getBody()).get("deleted")).isEqualTo(1L);
    }

    @Test
    @DisplayName("deleteComponent — не знайдено — 404")
    void deleteComponent_notFound_returns404() {
        when(componentRepository.existsById(99L)).thenReturn(false);
        var response = controller.deleteComponent(99L);
        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    @DisplayName("updateComponent — оновлення ціни")
    void updateComponent_updatesPrice() {
        Component existing = sample();
        when(componentRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(componentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Component patch = new Component();
        patch.setPrice(BigDecimal.valueOf(9999));

        var response = controller.updateComponent(1L, patch);
        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(((Component) response.getBody()).getPrice()).isEqualByComparingTo(BigDecimal.valueOf(9999));
    }

    @Test
    @DisplayName("stats — повертає правильні значення")
    void stats_returnsCorrectValues() {
        when(componentRepository.count()).thenReturn(50L);
        when(userRepository.count()).thenReturn(10L);
        when(orderRepository.count()).thenReturn(5L);
        when(orderRepository.findAll()).thenReturn(List.of());

        var result = controller.stats();
        assertThat(result.get("components")).isEqualTo(50L);
        assertThat(result.get("users")).isEqualTo(10L);
        assertThat(result.get("orders")).isEqualTo(5L);
    }
}
