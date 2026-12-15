package dev.bayjf.extraction.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "抽取响应")
public record ExtractResponse(
        @Schema(description = "抽取结果")
        ExtractionResult result,

        @Schema(description = "实际使用的模型名", example = "gpt-4o-mini")
        String model,

        @Schema(description = "耗时（毫秒）", example = "1234")
        long durationMs
) {
}