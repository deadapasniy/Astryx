package com.example.astryx.controller;

import com.example.astryx.entity.Component;
import com.example.astryx.repository.ComponentRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/components")
@CrossOrigin(origins = "*")
@Tag(name = "Components", description = "Каталог комплектуючих")
public class ComponentController {

    private final ComponentRepository componentRepository;

    public ComponentController(ComponentRepository componentRepository) {
        this.componentRepository = componentRepository;
    }

    @GetMapping
    public List<Component> getAllComponents(@RequestParam(required = false) String category) {
        if (category != null) {
            return componentRepository.findByCategory(category);
        }
        return componentRepository.findAll();
    }

    @GetMapping("/motherboards/compatible")
    public List<Component> getCompatibleMotherboards(@RequestParam String socketType) {
        return componentRepository.findByCategoryAndSocketType("MOTHERBOARD", socketType);
    }
}
