package com.example.astryx.service;

import com.example.astryx.entity.Component;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CompatibilityValidatorServiceTest {

    private CompatibilityValidatorService service;

    @BeforeEach
    void setUp() {
        service = new CompatibilityValidatorService();
    }

    @Test
    @DisplayName("Сокет CPU та материнської плати збігається — сумісно")
    void validateSocket_matchingSockets_returnsTrue() {
        Component cpu = cpu("LGA1700");
        Component mb  = motherboard("LGA1700");
        assertThat(service.validateSocket(cpu, mb)).isTrue();
    }

    @Test
    @DisplayName("Різні сокети CPU та материнської плати — несумісно")
    void validateSocket_differentSockets_returnsFalse() {
        Component cpu = cpu("AM5");
        Component mb  = motherboard("LGA1700");
        assertThat(service.validateSocket(cpu, mb)).isFalse();
    }

    @Test
    @DisplayName("Сокет CPU null — несумісно")
    void validateSocket_nullCpuSocket_returnsFalse() {
        Component cpu = cpu(null);
        Component mb  = motherboard("LGA1700");
        assertThat(service.validateSocket(cpu, mb)).isFalse();
    }

    @Test
    @DisplayName("validateSocket з null аргументами повертає false")
    void validateSocket_nullArguments_returnsFalse() {
        assertThat(service.validateSocket(null, motherboard("AM5"))).isFalse();
        assertThat(service.validateSocket(cpu("AM5"), null)).isFalse();
    }

    @Test
    @DisplayName("Тип пам'яті збігається — сумісно")
    void validateRamType_matchingRam_returnsTrue() {
        Component mb  = mbWithRam("DDR5");
        Component ram = ram("DDR5");
        assertThat(service.validateRamType(mb, ram)).isTrue();
    }

    @Test
    @DisplayName("Різний тип пам'яті — несумісно")
    void validateRamType_differentRam_returnsFalse() {
        Component mb  = mbWithRam("DDR4");
        Component ram = ram("DDR5");
        assertThat(service.validateRamType(mb, ram)).isFalse();
    }

    @Test
    @DisplayName("Розрахунок потужності без компонентів — 0")
    void calculateRequiredPower_emptyList_returnsZero() {
        assertThat(service.calculateRequiredPower(List.of())).isEqualTo(0);
    }

    @Test
    @DisplayName("Розрахунок потужності — 120% від споживання")
    void calculateRequiredPower_withComponents_returns120Percent() {
        Component c1 = componentWithPower(100);
        Component c2 = componentWithPower(200);
        // 300 * 1.2 = 360
        assertThat(service.calculateRequiredPower(List.of(c1, c2))).isEqualTo(360);
    }

    @Test
    @DisplayName("Блок живлення достатньої потужності — сумісно")
    void validatePowerSupply_sufficientPsu_returnsTrue() {
        List<Component> comps = List.of(componentWithPower(300));
        Component psu = psu(500); // 300 * 1.2 = 360 < 500
        assertThat(service.validatePowerSupply(comps, psu)).isTrue();
    }

    @Test
    @DisplayName("Блок живлення недостатньої потужності — несумісно")
    void validatePowerSupply_insufficientPsu_returnsFalse() {
        List<Component> comps = List.of(componentWithPower(300));
        Component psu = psu(350); // 300 * 1.2 = 360 > 350
        assertThat(service.validatePowerSupply(comps, psu)).isFalse();
    }

    @Test
    @DisplayName("PSU null — несумісно")
    void validatePowerSupply_nullPsu_returnsFalse() {
        assertThat(service.validatePowerSupply(List.of(), null)).isFalse();
    }

    /* ── helpers ── */
    private Component cpu(String socket) {
        Component c = new Component(); c.setCategory("CPU"); c.setSocketType(socket);
        c.setName("CPU"); c.setBrand("Intel"); c.setPrice(BigDecimal.ONE); c.setStockQuantity(1);
        return c;
    }

    private Component motherboard(String socket) {
        Component c = new Component(); c.setCategory("MOTHERBOARD"); c.setSocketType(socket);
        c.setName("MB"); c.setBrand("ASUS"); c.setPrice(BigDecimal.ONE); c.setStockQuantity(1);
        return c;
    }

    private Component mbWithRam(String ramType) {
        Component c = motherboard("LGA1700"); c.setRamType(ramType);
        return c;
    }

    private Component ram(String ramType) {
        Component c = new Component(); c.setCategory("RAM"); c.setRamType(ramType);
        c.setName("RAM"); c.setBrand("Kingston"); c.setPrice(BigDecimal.ONE); c.setStockQuantity(1);
        return c;
    }

    private Component componentWithPower(int watts) {
        Component c = new Component(); c.setCategory("GPU");
        c.setName("GPU"); c.setBrand("NVIDIA"); c.setPrice(BigDecimal.ONE); c.setStockQuantity(1);
        c.setPowerConsumptionW(watts);
        return c;
    }

    private Component psu(int capacity) {
        Component c = new Component(); c.setCategory("PSU");
        c.setName("PSU"); c.setBrand("Corsair"); c.setPrice(BigDecimal.ONE); c.setStockQuantity(1);
        c.setPowerCapacityW(capacity);
        return c;
    }
}
