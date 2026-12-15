package dev.bayjf.extraction.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "健康检查响应")
public record HealthResponse(
        @Schema(description = "服务状态", example = "UP") String status,
        @Schema(description = "服务名", example = "extraction-service") String service,
        @Schema(description = "当前时间（ISO-8601）") String time
) {
}