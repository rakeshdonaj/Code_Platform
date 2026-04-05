package com.codejudge.controller.dto;

import lombok.Data;

@Data
public class SubmitRequest {
    private Long problemId;
    private String code;
    private String language;
}
