package com.example.astryx.controller;

import com.example.astryx.entity.Component;
import com.example.astryx.entity.PcBuild;
import com.example.astryx.repository.ComponentRepository;
import com.example.astryx.repository.PcBuildRepository;
import com.example.astryx.service.CompatibilityValidatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/builds")
@CrossOrigin(origins = "*")
public class PcBuildController {

    private final PcBuildRepository pcBuildRepository;
    private final ComponentRepository componentRepository;
    private final CompatibilityValidatorService validatorService;

    public PcBuildController(PcBuildRepository pcBuildRepository,
                             ComponentRepository componentRepository,
                             CompatibilityValidatorService validatorService) {
        this.pcBuildRepository = pcBuildRepository;
        this.componentRepository = componentRepository;
        this.validatorService = validatorService;
    }

    @PostMapping("/create")
    public PcBuild createBuild() {
        PcBuild newBuild = new PcBuild();
        return pcBuildRepository.save(newBuild);
    }

    @GetMapping("/{buildId}")
    public ResponseEntity<PcBuild> getBuild(@PathVariable Long buildId) {
        return pcBuildRepository.findById(buildId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{buildId}/add-component/{componentId}")
    public ResponseEntity<?> addComponent(@PathVariable Long buildId, @PathVariable Long componentId) {
        Optional<PcBuild> buildOpt = pcBuildRepository.findById(buildId);
        Optional<Component> componentOpt = componentRepository.findById(componentId);

        if (buildOpt.isEmpty() || componentOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Помилка: Збірку або деталь не знайдено");
        }

        PcBuild build = buildOpt.get();
        Component newComponent = componentOpt.get();

        Component existingCpu = build.getComponents().stream()
                .filter(c -> c.getCategory().equals("CPU")).findFirst().orElse(null);
        Component existingMb = build.getComponents().stream()
                .filter(c -> c.getCategory().equals("MOTHERBOARD")).findFirst().orElse(null);

        if (newComponent.getCategory().equals("MOTHERBOARD") && existingCpu != null) {
            if (!validatorService.validateSocket(existingCpu, newComponent)) {
                return ResponseEntity.badRequest().body("Помилка: Несумісний сокет! Процесор вимагає " + existingCpu.getSocketType());
            }
        }
        if (newComponent.getCategory().equals("CPU") && existingMb != null) {
            if (!validatorService.validateSocket(newComponent, existingMb)) {
                return ResponseEntity.badRequest().body("Помилка: Несумісний сокет! Материнська плата підтримує " + existingMb.getSocketType());
            }
        }

        build.getComponents().add(newComponent);

        build.setTotalPrice(build.getTotalPrice().add(newComponent.getPrice()));

        pcBuildRepository.save(build);

        return ResponseEntity.ok(build);
    }

    @DeleteMapping("/{buildId}/remove-component/{componentId}")
    public ResponseEntity<?> removeComponent(@PathVariable Long buildId, @PathVariable Long componentId) {
        Optional<PcBuild> buildOpt = pcBuildRepository.findById(buildId);
        Optional<Component> componentOpt = componentRepository.findById(componentId);

        if (buildOpt.isEmpty() || componentOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Помилка: Збірку або деталь не знайдено");
        }

        PcBuild build = buildOpt.get();
        Component component = componentOpt.get();

        boolean removed = build.getComponents().remove(component);
        if (!removed) {
            return ResponseEntity.badRequest().body("Компонент не знайдено у збірці");
        }

        build.setTotalPrice(build.getTotalPrice().subtract(component.getPrice()));
        pcBuildRepository.save(build);

        return ResponseEntity.ok(build);
    }
}