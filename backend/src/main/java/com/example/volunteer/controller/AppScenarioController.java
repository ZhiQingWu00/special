package com.example.volunteer.controller;

import com.example.volunteer.model.Scenario;
import com.example.volunteer.service.ScenarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序情景模拟只读控制器
 */
@RestController
@RequestMapping("/api/app/simulation")
public class AppScenarioController {

    private final ScenarioService scenarioService;

    @Autowired
    public AppScenarioController(ScenarioService scenarioService) {
        this.scenarioService = scenarioService;
    }

    @GetMapping
    public ResponseEntity<List<Scenario>> getScenarioList() {
        return ResponseEntity.ok(scenarioService.getScenarioList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Scenario> getScenarioById(@PathVariable Long id) {
        Scenario scenario = scenarioService.getScenarioById(id);
        if (scenario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(scenario);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Scenario>> getScenariosByType(@PathVariable String type) {
        return ResponseEntity.ok(scenarioService.getScenariosByType(type));
    }

    /**
     * 场景详情（兼容历史前端字段）
     */
    @GetMapping("/detail/{id}")
    public ResponseEntity<Map<String, Object>> getScenarioDetail(@PathVariable Long id) {
        Scenario scenario = scenarioService.getScenarioById(id);
        if (scenario == null) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> data = new HashMap<>();
        data.put("id", scenario.getId());
        data.put("title", scenario.getTitle());
        data.put("description", scenario.getDescription());
        data.put("type", scenario.getType());
        data.put("imageUrl", scenario.getImageUrl());
        data.put("explanation", scenario.getExplanation());
        data.put("bestPractice", scenario.getBestPractice());
        data.put("difficulty", 2);

        List<Map<String, Object>> choices = new ArrayList<>();
        List<String> options = scenario.getOptions() == null ? new ArrayList<>() : scenario.getOptions();
        for (int i = 0; i < options.size(); i++) {
            Map<String, Object> choice = new HashMap<>();
            choice.put("id", i + 1);
            choice.put("content", options.get(i));
            choice.put("isCorrect", scenario.getCorrectAnswer() != null && scenario.getCorrectAnswer() == i);
            choices.add(choice);
        }
        data.put("choices", choices);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", data);
        return ResponseEntity.ok(response);
    }
}
