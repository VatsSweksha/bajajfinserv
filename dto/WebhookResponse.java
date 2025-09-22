package com.example.bajaj_finserv_task.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class WebhookResponse {
    @JsonProperty("webhookUrl")
    private String webhookUrl;

    @JsonProperty("accessToken")
    private String accessToken;
}