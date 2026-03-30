package com.example.volunteer.controller;

import com.example.volunteer.model.SimulationRecord;
import com.example.volunteer.model.User;
import com.example.volunteer.service.SimulationRecordService;
import com.example.volunteer.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 模拟记录控制器，处理模拟记录相关的API请求
 */
@RestController
@RequestMapping({"/api/app/simulation/records", "/api/admin/simulation/records"})
public class SimulationRecordController {

    private final SimulationRecordService simulationRecordService;
    private final UserService userService;

    @Autowired
    public SimulationRecordController(SimulationRecordService simulationRecordService, UserService userService) {
        this.simulationRecordService = simulationRecordService;
        this.userService = userService;
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        String identifier = principal instanceof UserDetails
                ? ((UserDetails) principal).getUsername()
                : String.valueOf(principal);
        User user = userService.getByOpenid(identifier);
        if (user == null) {
            user = userService.getByUsername(identifier);
        }
        return user;
    }

    /**
     * 创建模拟记录
     * @param record 模拟记录对象
     * @return 创建的模拟记录
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createSimulationRecord(Authentication authentication, @RequestBody Map<String, Object> payload) {
        User user = getCurrentUser(authentication);
        if (user == null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "用户未认证");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        SimulationRecord record = new SimulationRecord();
        record.setUserId(user.getId());
        record.setScenarioId(toLong(payload.get("scenarioId")));

        Integer selectedOption = toInteger(payload.get("selectedOption"));
        if (selectedOption == null) {
            // 兼容历史字段 choiceId（从1开始）
            Integer choiceId = toInteger(payload.get("choiceId"));
            if (choiceId != null) {
                selectedOption = Math.max(0, choiceId - 1);
            }
        }
        record.setSelectedOption(selectedOption);
        record.setIsCorrect(toBoolean(payload.get("isCorrect")));
        record.setCreateTime(LocalDateTime.now());

        boolean result = simulationRecordService.saveSimulationRecord(record);
        if (result) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", record);
            return ResponseEntity.ok(response);
        } else {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "创建模拟记录失败");
            return ResponseEntity.badRequest().body(response);
        }
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (Exception e) {
            return null;
        }
    }

    private Integer toInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return null;
        }
    }

    private Boolean toBoolean(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        return "true".equalsIgnoreCase(String.valueOf(value)) || "1".equals(String.valueOf(value));
    }

    /**
     * 获取用户的模拟记录列表
     * @param userId 用户ID
     * @return 模拟记录列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SimulationRecord>> getSimulationRecordsByUserId(@PathVariable Long userId) {
        List<SimulationRecord> records = simulationRecordService.getSimulationRecordsByUserId(userId);
        return ResponseEntity.ok(records);
    }

    /**
     * 获取用户在特定情景的模拟记录
     * @param userId 用户ID
     * @param scenarioId 情景ID
     * @return 模拟记录
     */
    @GetMapping("/user/{userId}/scenario/{scenarioId}")
    public ResponseEntity<SimulationRecord> getSimulationRecordByUserIdAndScenarioId(
            @PathVariable Long userId, 
            @PathVariable Long scenarioId) {
        SimulationRecord record = simulationRecordService.getSimulationRecordByUserIdAndScenarioId(userId, scenarioId);
        if (record != null) {
            return ResponseEntity.ok(record);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
