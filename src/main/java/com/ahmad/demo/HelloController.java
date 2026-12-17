package com.ahmad.demo;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Code-First: the mapping is written in Java, and springdoc documents it from these annotations. */
@RestController
@Tag(name = "Hello", description = "Simple greeting endpoint")
public class HelloController {

    @GetMapping(value = "/hello", produces = "text/plain")
    @Operation(summary = "Say hello", operationId = "hello")
    public String hello() {
        return "Hello, Spring Boot!";
    }
}
