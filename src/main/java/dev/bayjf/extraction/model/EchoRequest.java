package dev.bayjf.extraction.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "回显请求")
public record EchoRequest(
        @Schema(description = "要回显的消息", example = "hello") String message
) {
}