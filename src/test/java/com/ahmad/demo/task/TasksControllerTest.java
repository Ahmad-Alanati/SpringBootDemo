package com.ahmad.demo.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** Checks that the controller honours the contract in tasks-api.yaml. */
@WebMvcTest(TasksController.class)
class TasksControllerTest {

    @Autowired
    MockMvcTester mvc;

    @MockitoBean
    TaskService service;

    private static TaskEntity task(long id, String title) {
        TaskEntity t = new TaskEntity();
        t.setId(id);
        t.setTitle(title);
        t.setStatus(TaskStatus.TODO);
        t.setCreatedAt(OffsetDateTime.parse("2026-12-17T10:00:00Z"));
        return t;
    }

    @Test
    void listsTasks() {
        given(service.list(null)).willReturn(List.of(task(1, "First")));

        assertThat(mvc.get().uri("/api/tasks"))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].title").isEqualTo("First");
    }

    @Test
    void createsTaskAndReturns201() {
        given(service.create(eq("New"), isNull(), isNull(), isNull())).willReturn(task(7, "New"));

        assertThat(mvc.post().uri("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"New\"}"))
                .hasStatus(HttpStatus.CREATED)
                .hasHeader("Location", "/api/tasks/7")
                .bodyJson().extractingPath("$.status").isEqualTo("TODO");
    }

    @Test
    void rejectsMissingTitleAsTheContractRequires() {
        assertThat(mvc.post().uri("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\":\"no title\"}"))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.status").isEqualTo(400);
    }

    @Test
    void returns404WithApiError() {
        given(service.get(any())).willThrow(new TaskNotFoundException(42L));

        assertThat(mvc.get().uri("/api/tasks/42"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson().extractingPath("$.message").isEqualTo("Task 42 not found");
    }
}
