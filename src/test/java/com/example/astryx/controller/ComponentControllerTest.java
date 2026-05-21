package com.example.astryx.controller;

import com.example.astryx.entity.Component;
import com.example.astryx.repository.ComponentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComponentControllerTest {

    @Mock
    ComponentRepository componentRepository;

    @InjectMocks
    ComponentController controller;

    private Component sample(Long id, String category) {
        Component c = new Component();
        c.setId(id);
        c.setName("Test " + category);
        c.setCategory(category);
        c.setBrand("TestBrand");
        c.setPrice(BigDecimal.valueOf(1000));
        c.setStockQuantity(5);
        return c;
    }

    @Test
    @DisplayName("getAllComponents без фільтра — повертає всі")
    void getAllComponents_noFilter_returnsAll() {
        when(componentRepository.findAll()).thenReturn(List.of(
            sample(1L, "CPU"), sample(2L, "GPU")
        ));

        var result = controller.getAllComponents(null);
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getCategory()).isEqualTo("CPU");
        assertThat(result.get(1).getCategory()).isEqualTo("GPU");
    }

    @Test
    @DisplayName("getAllComponents з категорією — повертає відфільтровані")
    void getAllComponents_withCategory_returnsFiltered() {
        when(componentRepository.findByCategory("CPU")).thenReturn(
            List.of(sample(1L, "CPU"))
        );

        var result = controller.getAllComponents("CPU");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCategory()).isEqualTo("CPU");
    }

    @Test
    @DisplayName("getAllComponents — порожній список")
    void getAllComponents_empty_returnsEmpty() {
        when(componentRepository.findAll()).thenReturn(List.of());
        assertThat(controller.getAllComponents(null)).isEmpty();
    }

    @Test
    @DisplayName("getCompatibleMotherboards — фільтрує по сокету")
    void getCompatibleMotherboards_filtersBySocket() {
        Component mb = sample(1L, "MOTHERBOARD");
        mb.setSocketType("LGA1700");
        when(componentRepository.findByCategoryAndSocketType("MOTHERBOARD", "LGA1700"))
            .thenReturn(List.of(mb));

        var result = controller.getCompatibleMotherboards("LGA1700");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getSocketType()).isEqualTo("LGA1700");
    }

    @Test
    @DisplayName("getAllComponents — перевірка ціни та бренду")
    void getAllComponents_responseHasPriceAndBrand() {
        Component c = sample(3L, "RAM");
        c.setPrice(BigDecimal.valueOf(4200));
        c.setBrand("Kingston");
        when(componentRepository.findAll()).thenReturn(List.of(c));

        var result = controller.getAllComponents(null);
        assertThat(result.get(0).getPrice()).isEqualByComparingTo(BigDecimal.valueOf(4200));
        assertThat(result.get(0).getBrand()).isEqualTo("Kingston");
    }
}
