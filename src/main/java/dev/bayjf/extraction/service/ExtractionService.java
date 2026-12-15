package dev.bayjf.extraction.service;

import dev.bayjf.extraction.agent.ExtractionAgent;
import dev.bayjf.extraction.model.ExtractRequest;
import dev.bayjf.extraction.model.ExtractResponse;
import dev.bayjf.extraction.model.ExtractionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 抽取业务：补默认指令、计时、组装响应。
 */
public class ExtractionService {

    private static final Logger log = LoggerFactory.getLogger(ExtractionService.class);

    static final String DEFAULT_INSTRUCTION = "抽取文档中的关键信息（例如实体、日期、金额、编号、结论等）";

    private final ExtractionAgent agent;
    private final String modelName;

    public ExtractionService(ExtractionAgent agent, String modelName) {
        this.agent = agent;
        this.modelName = modelName;
    }

    public ExtractResponse extract(ExtractRequest request) {
        String instruction = (request.instruction() == null || request.instruction().isBlank())
                ? DEFAULT_INSTRUCTION
                : request.instruction().trim();

        long start = System.nanoTime();
        ExtractionResult result = agent.extract(request.text(), instruction);
        long durationMs = (System.nanoTime() - start) / 1_000_000;

        log.info("extract done in {} ms (model={}, fields={})",
                durationMs, modelName, result == null || result.fields() == null ? 0 : result.fields().size());
        return new ExtractResponse(result, modelName, durationMs);
    }
}