package dev.bayjf.extraction.model;

import dev.langchain4j.model.output.structured.Description;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "抽取到的单个字段")
public record ExtractedField(
        @Description("字段名，例如：甲方、签署日期、合同金额")
        @Schema(description = "字段名", example = "甲方")
        String name,

        @Description("字段值，必须来自原文，不要编造")
        @Schema(description = "字段值", example = "某某科技有限公司")
        String value,

        @Description("支撑该取值的原文片段（照抄原文）")
        @Schema(description = "支撑该取值的原文片段", example = "甲方：某某科技有限公司")
        String evidence
) {
}