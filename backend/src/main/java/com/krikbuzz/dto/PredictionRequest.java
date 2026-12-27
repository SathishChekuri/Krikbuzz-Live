package com.krikbuzz.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PredictionRequest {

    @NotNull
    private Integer innings;

    @NotNull
    private Integer over;

    @NotBlank
    private String bucket;
}
