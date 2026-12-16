package com.example.taskflow.client;

import com.example.taskflow.dto.PredictRequest;
import com.example.taskflow.dto.PredictResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PriorityClient {
    private final RestClient rest;

    public PriorityClient(@Value("${app.ml.base-url}") String baseUrl) {
        this.rest = RestClient.create(baseUrl);
    }

    public PredictResponse predict(PredictRequest request) {
        return rest.post().uri("/predict").body(request).retrieve().body(PredictResponse.class);
    }
}