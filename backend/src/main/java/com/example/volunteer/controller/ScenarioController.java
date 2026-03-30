package com.example.volunteer.controller;

import com.example.volunteer.model.Scenario;
import com.example.volunteer.service.ScenarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 情景模拟控制器，处理情景模拟相关的API请求
 */
@RestController
@RequestMapping("/api/admin/simulation")
public class ScenarioController {

    private final ScenarioService scenarioService;

    @Autowired
    public ScenarioController(ScenarioService scenarioService) {
        this.scenarioService = scenarioService;
    }

    /**
     * 获取情景列表
     * @return 情景列表
     */
    @GetMapping
    public ResponseEntity<List<Scenario>> getScenarioList() {
        List<Scenario> scenarioList = scenarioService.getScenarioList();
        return ResponseEntity.ok(scenarioList);
    }

    /**
     * 根据ID获取情景详情
     * @param id 情景ID
     * @return 情景详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Scenario> getScenarioById(@PathVariable Long id) {
        Scenario scenario = scenarioService.getScenarioById(id);
        if (scenario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(scenario);
    }

    /**
     * 根据类型获取情景列表
     * @param type 情景类型
     * @return 情景列表
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Scenario>> getScenariosByType(@PathVariable String type) {
        List<Scenario> scenarioList = scenarioService.getScenariosByType(type);
        return ResponseEntity.ok(scenarioList);
    }

    /**
     * 创建情景
     * @param scenario 情景对象
     * @return 创建的情景
     */
    @PostMapping
    public ResponseEntity<Scenario> createScenario(@RequestBody Scenario scenario) {
        System.out.println("收到创建场景请求，参数：" + scenario);
        try {
            boolean saved = scenarioService.save(scenario);
            System.out.println("创建场景结果：" + saved);
            if (saved) {
                return ResponseEntity.ok(scenario);
            } else {
                System.out.println("创建场景失败，保存结果为false");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        } catch (Exception e) {
            System.out.println("创建场景异常：" + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * 更新情景
     * @param id 情景ID
     * @param scenario 情景对象
     * @return 更新后的情景
     */
    @PutMapping("/{id}")
    public ResponseEntity<Scenario> updateScenario(@PathVariable Long id, @RequestBody Scenario scenario) {
        // 检查情景是否存在
        Scenario existingScenario = scenarioService.getScenarioById(id);
        if (existingScenario == null) {
            return ResponseEntity.notFound().build();
        }
        // 设置ID，确保更新的是指定的情景
        scenario.setId(id);
        boolean updated = scenarioService.updateById(scenario);
        if (updated) {
            return ResponseEntity.ok(scenario);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 删除情景
     * @param id 情景ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScenario(@PathVariable Long id) {
        // 检查情景是否存在
        Scenario existingScenario = scenarioService.getScenarioById(id);
        if (existingScenario == null) {
            return ResponseEntity.notFound().build();
        }
        scenarioService.removeById(id);
        return ResponseEntity.noContent().build();
    }
}
