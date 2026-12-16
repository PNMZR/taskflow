// PredictResponse.java
package com.example.taskflow.dto;

public record PredictResponse(String priority, int code, double confidence) {}