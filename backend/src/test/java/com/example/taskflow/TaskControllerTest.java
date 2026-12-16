package com.example.taskflow;

import com.example.taskflow.dto.AuthRequest;
import com.example.taskflow.dto.AuthResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class TaskControllerTest {

    @Autowired
    RestTestClient client;

    @Test
    void registerReturnsToken() {
        var resp = client.post().uri("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .body(new AuthRequest("t@example.com", "password123"))
            .exchange()
            .expectStatus().isOk()
            .returnResult(AuthResponse.class)
            .getResponseBody();
        assertThat(resp.token()).isNotBlank();
    }
}