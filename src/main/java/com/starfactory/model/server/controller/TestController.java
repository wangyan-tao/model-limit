package com.starfactory.model.server.controller;

/**
 * author: tianc
 * createTime: 2025/4/2 17:26
 * description:
 */
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/ping")
    public String ping() {
        return "pong";
    }

    @PostMapping("/ping")
    public String ping1() {
        return "pong1";
    }
}
