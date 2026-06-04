package com.example.astryx.controller;

import com.example.astryx.entity.Component;
import com.example.astryx.entity.PcBuild;
import com.example.astryx.exception.IncompatibleComponentException;
import com.example.astryx.exception.ResourceNotFoundException;
import com.example.astryx.repository.ComponentRepository;
import com.example.astryx.repository.PcBuildRepository;
import com.example.astryx.service.CompatibilityValidatorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/builds")
@CrossOrigin(origins = "*")
@Tag(name = "PC Builds", description = "Управління збірками ПК та їх компонентами")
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
        PcBuild saved = pcBuildRepository.save(newBuild);
        log.info("Created new build id={}", saved.getId());
        return saved;
    }

    @GetMapping("/{buildId}")
    public ResponseEntity<PcBuild> getBuild(@PathVariable Long buildId) {
        return pcBuildRepository.findById(buildId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Додати компонент до збірки з перевіркою сумісності сокету")
    @ApiResponse(responseCode = "200", description = "Компонент додано")
    @ApiResponse(responseCode = "400", description = "Несумісний сокет")
    @ApiResponse(responseCode = "404", description = "Збірку або компонент не знайдено")
    @PostMapping("/{buildId}/add-component/{componentId}")
    public ResponseEntity<?> addComponent(@PathVariable Long buildId, @PathVariable Long componentId) {
        PcBuild build = pcBuildRepository.findById(buildId)
            .orElseThrow(() -> new ResourceNotFoundException("Збірку не знайдено: " + buildId));
        Component newComponent = componentRepository.findById(componentId)
            .orElseThrow(() -> new ResourceNotFoundException("Компонент не знайдено: " + componentId));

        Component existingCpu = build.getComponents().stream()
                .filter(c -> "CPU".equals(c.getCategory())).findFirst().orElse(null);
        Component existingMb = build.getComponents().stream()
                .filter(c -> "MOTHERBOARD".equals(c.getCategory())).findFirst().orElse(null);

        if ("MOTHERBOARD".equals(newComponent.getCategory()) && existingCpu != null) {
            if (!validatorService.validateSocket(existingCpu, newComponent)) {
                log.warn("Socket mismatch: CPU={} MB={}", existingCpu.getSocketType(), newComponent.getSocketType());
                throw new IncompatibleComponentException(
                    "Несумісний сокет! Процесор вимагає " + existingCpu.getSocketType());
            }
        }
        if ("CPU".equals(newComponent.getCategory()) && existingMb != null) {
            if (!validatorService.validateSocket(newComponent, existingMb)) {
                log.warn("Socket mismatch: CPU={} MB={}", newComponent.getSocketType(), existingMb.getSocketType());
                throw new IncompatibleComponentException(
                    "Несумісний сокет! Материнська плата підтримує " + existingMb.getSocketType());
            }
        }

        build.getComponents().add(newComponent);
        build.setTotalPrice(build.getTotalPrice().add(newComponent.getPrice()));
        pcBuildRepository.save(build);

        log.info("Added component id={} to build id={}", componentId, buildId);
        return ResponseEntity.ok(build);
    }

    @DeleteMapping("/{buildId}/remove-component/{componentId}")
    public ResponseEntity<?> removeComponent(@PathVariable Long buildId, @PathVariable Long componentId) {
        PcBuild build = pcBuildRepository.findById(buildId)
            .orElseThrow(() -> new ResourceNotFoundException("Збірку не знайдено: " + buildId));
        Component component = componentRepository.findById(componentId)
            .orElseThrow(() -> new ResourceNotFoundException("Компонент не знайдено: " + componentId));

        if (!build.getComponents().remove(component)) {
            throw new IllegalArgumentException("Компонент не знайдено у збірці");
        }

        build.setTotalPrice(build.getTotalPrice().subtract(component.getPrice()));
        pcBuildRepository.save(build);

        log.info("Removed component id={} from build id={}", componentId, buildId);
        return ResponseEntity.ok(build);
    }
}
