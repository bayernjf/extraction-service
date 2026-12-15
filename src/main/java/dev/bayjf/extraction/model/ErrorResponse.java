package dev.bayjf.extraction.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "错误响应")
public record ErrorResponse(
        @Schema(description = "错误码", example = "INVALID_REQUEST")
        String error,

        @Schema(description = "错误信息")
        String message
) {
}