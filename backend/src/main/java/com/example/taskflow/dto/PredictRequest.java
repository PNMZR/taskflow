// PredictRequest.java
package com.example.taskflow.dto;

public record PredictRequest(int title_len, int desc_len, int urgent_kw, int hour) {}