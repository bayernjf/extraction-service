package dev.bayjf.extraction.agent;

import dev.bayjf.extraction.model.ExtractionResult;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

/**
 * 文档信息抽取 Agent：LangChain4j AiService 接口，由 {@code AiServices.builder(...)} 生成实现。
 */
public interface ExtractionAgent {

    @SystemMessage("""
            你是一个严谨的文档信息抽取助手。
            根据用户给出的抽取要求和文档内容，抽取结构化信息：
            1. 只依据文档内容作答，文档里没有的信息不要编造，宁缺毋滥；
            2. 每个字段的 evidence 必须照抄原文中的支撑片段；
            3. summary 用简洁的中文概括文档要点。
            """)
    @UserMessage("""
            抽取要求：{{instruction}}

            文档内容：
            ---
            {{text}}
            ---
            """)
    ExtractionResult extract(@V("text") String text, @V("instruction") String instruction);
}