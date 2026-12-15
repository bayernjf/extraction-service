package dev.bayjf.extraction.resource;

import dev.bayjf.extraction.config.LlmConfig;
import dev.bayjf.extraction.model.ErrorResponse;
import dev.bayjf.extraction.model.ExtractRequest;
import dev.bayjf.extraction.model.ExtractResponse;
import dev.bayjf.extraction.service.ExtractionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Path("/api/extract")
@Tag(name = "Extraction", description = "文档信息抽取")
public class ExtractionResource {

    private static final Logger log = LoggerFactory.getLogger(ExtractionResource.class);

    /** 未配置 LLM 时为 null */
    private final ExtractionService service;

    public ExtractionResource(ExtractionService service) {
        this.service = service;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "抽取文档信息",
            description = "对一段文本做结构化信息抽取，返回摘要 + 带原文证据（evidence）的字段列表")
    @ApiResponse(responseCode = "200", description = "抽取成功",
            content = @Content(schema = @Schema(implementation = ExtractResponse.class)))
    @ApiResponse(responseCode = "400", description = "请求参数不合法",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "未配置大模型（缺少 EXTRACTION_LLM_API_KEY）",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "502", description = "调用大模型失败",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Response extract(ExtractRequest request) {
        if (request == null || request.text() == null || request.text().isBlank()) {
            return error(400, "INVALID_REQUEST", "text 不能为空");
        }
        if (service == null) {
            return error(503, "LLM_NOT_CONFIGURED",
                    "未配置大模型：请设置环境变量 " + LlmConfig.ENV_API_KEY + "（以及可选的 "
                            + LlmConfig.ENV_BASE_URL + " / " + LlmConfig.ENV_MODEL + "）后重启服务");
        }
        try {
            return Response.ok(service.extract(request), MediaType.APPLICATION_JSON_TYPE).build();
        } catch (Exception e) {
            log.error("extract failed", e);
            return error(502, "LLM_ERROR", "调用大模型失败：" + e.getMessage());
        }
    }

    private static Response error(int status, String code, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ErrorResponse(code, message))
                .build();
    }
}