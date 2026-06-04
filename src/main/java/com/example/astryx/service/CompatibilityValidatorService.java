package com.example.astryx.service;

import com.example.astryx.entity.Component;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class CompatibilityValidatorService {

    private static final double POWER_MARGIN_MULTIPLIER = 1.20;

    public boolean validateSocket(Component cpu, Component motherboard) {
        if (cpu == null || motherboard == null || cpu.getSocketType() == null) {
            return false;
        }
        boolean compatible = cpu.getSocketType().equalsIgnoreCase(motherboard.getSocketType());
        if (!compatible) {
            log.warn("Socket mismatch: CPU={} MB={}", cpu.getSocketType(), motherboard.getSocketType());
        }
        return compatible;
    }

    public boolean validateRamType(Component motherboard, Component ram) {
        if (motherboard == null || ram == null || motherboard.getRamType() == null) {
            return false;
        }
        return motherboard.getRamType().equalsIgnoreCase(ram.getRamType());
    }

    public int calculateRequiredPower(List<Component> buildComponents) {
        int totalConsumption = 0;
        for (Component component : buildComponents) {
            if (component.getPowerConsumptionW() != null) {
                totalConsumption += component.getPowerConsumptionW();
            }
        }
        return (int) Math.ceil(totalConsumption * POWER_MARGIN_MULTIPLIER);
    }

    public boolean validatePowerSupply(List<Component> buildComponents, Component psu) {
        if (psu == null || psu.getPowerCapacityW() == null) {
            return false;
        }
        int requiredPower = calculateRequiredPower(buildComponents);
        return psu.getPowerCapacityW() >= requiredPower;
    }
}
