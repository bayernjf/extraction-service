package dev.bayjf.extraction.model;

import dev.langchain4j.model.output.structured.Description;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "结构化抽取结果")
public record ExtractionResult(
        @Description("文档的简要摘要（中文，1-3 句）")
        @Schema(description = "文档的简要摘要")
        String summary,

        @Description("抽取到的字段列表；没有可抽取的信息时返回空数组")
        @Schema(description = "抽取到的字段列表")
        List<ExtractedField> fields
) {
}