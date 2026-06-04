package com.example.astryx.controller;

import com.example.astryx.entity.Component;
import com.example.astryx.repository.ComponentRepository;
import com.example.astryx.service.CompatibilityValidatorService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/validate")
@CrossOrigin(origins = "*")
@Tag(name = "Validation", description = "Перевірка сумісності компонентів")
public class ValidationController {

    private final ComponentRepository componentRepository;
    private final CompatibilityValidatorService validatorService;

    public ValidationController(ComponentRepository componentRepository, CompatibilityValidatorService validatorService) {
        this.componentRepository = componentRepository;
        this.validatorService = validatorService;
    }

    @GetMapping("/socket")
    public String checkSocket(@RequestParam Long cpuId, @RequestParam Long mbId) {
        Component cpu = componentRepository.findById(cpuId).orElse(null);
        Component mb = componentRepository.findById(mbId).orElse(null);

        if (cpu == null || mb == null) {
            return "Помилка: Компонент не знайдено";
        }

        boolean isCompatible = validatorService.validateSocket(cpu, mb);

        if (isCompatible) {
            return "Сумісно! Сокет збігається: " + cpu.getSocketType();
        } else {
            return "Несумісно! Процесор має сокет " + cpu.getSocketType() +
                    ", а материнська плата - " + mb.getSocketType();
        }
    }

    @GetMapping("/power")
    public String checkPower(@RequestParam Long cpuId, @RequestParam Long gpuId, @RequestParam Long psuId) {
        Component cpu = componentRepository.findById(cpuId).orElse(null);
        Component gpu = componentRepository.findById(gpuId).orElse(null);
        Component psu = componentRepository.findById(psuId).orElse(null);

        if (cpu == null || gpu == null || psu == null) return "Помилка: Компоненти не знайдено";

        int requiredPower = validatorService.calculateRequiredPower(List.of(cpu, gpu));
        boolean isEnough = validatorService.validatePowerSupply(List.of(cpu, gpu), psu);

        if (isEnough) {
            return "Живлення достатньо! Збірці потрібно: " + requiredPower +
                    "W, а ваш Блок живлення на: " + psu.getPowerCapacityW() + "W";
        } else {
            return "Заслабкий блок живлення! Збірці потрібно мінімум: " + requiredPower +
                    "W, а ви обрали БЖ лише на: " + psu.getPowerCapacityW() + "W";
        }
    }
}
