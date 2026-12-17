
package LOGIWISE.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/api/v1/health")
    public Map<String, Object> healthCheck() {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("project", "LOGIWISE");
        response.put("projectFullName",
                "Intelligent Logistics Cost Analysis and Optimization System");
        response.put("status", "RUNNING");
        response.put("backend", "Spring Boot");
        response.put("javaVersion",
                System.getProperty("java.version"));
        response.put("message",
                "LOGIWISE application is working successfully!");

        return response;
    }
}
