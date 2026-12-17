package com.ahmad.demo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/**
 * Code-First: there is no hand-written spec. This test checks that springdoc
 * generates one from the controllers. Like DemoApplicationTests, it starts the
 * whole app, so the database must be running.
 */
@SpringBootTest
@AutoConfigureMockMvc
class GeneratedSpecTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void specIsGeneratedFromTheControllers() {
        var spec = assertThat(mvc.get().uri("/v3/api-docs")).hasStatusOk().bodyJson();
        spec.extractingPath("$.paths['/hello'].get.operationId").isEqualTo("hello");
        spec.extractingPath("$.paths['/api/tasks/{id}'].get.operationId").isEqualTo("getTask");
        spec.extractingPath("$.components.schemas.TaskRequest.required[0]").isEqualTo("title");
        spec.extractingPath("$.components.schemas.TaskRequest.properties.title.maxLength").isEqualTo(120);
    }
}
