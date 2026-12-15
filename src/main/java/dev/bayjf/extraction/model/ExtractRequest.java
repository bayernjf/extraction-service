package dev.bayjf.extraction.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "抽取请求")
public record ExtractRequest(
        @Schema(description = "待抽取的文档文本", example = "甲方：某某科技有限公司；乙方：张三；签署日期：2026年12月1日；合同金额：人民币 100,000 元。")
        String text,
        @Schema(description = "抽取要求（可选，留空则抽取文档中的关键信息）", example = "抽取合同双方、签署日期、金额")
        String instruction
) {
}