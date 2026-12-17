package com.ahmad.demo;

import com.ahmad.demo.api.HelloApi;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * Implements the HelloApi interface generated from tasks-api.yaml.
 * The path (/hello), the HTTP method and the text/plain response type come from the contract.
 */
@RestController
public class HelloController implements HelloApi {

    @Override
    public ResponseEntity<String> hello() {
        return ResponseEntity.ok("Hello, Spring Boot!");
    }
}
