package dev.bayjf.extraction.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "回显响应")
public record EchoResponse(
        @Schema(description = "原样返回的消息", example = "hello") String echo,
        @Schema(description = "服务端收到请求的时间（ISO-8601）") String receivedAt
) {
}