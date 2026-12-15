package dev.bayjf.extraction;

import com.fasterxml.jackson.jakarta.rs.json.JacksonJsonProvider;
import dev.bayjf.extraction.agent.ExtractionAgent;
import dev.bayjf.extraction.config.LlmConfig;
import dev.bayjf.extraction.resource.EchoResource;
import dev.bayjf.extraction.resource.ExtractionResource;
import dev.bayjf.extraction.resource.HealthResource;
import dev.bayjf.extraction.service.ExtractionService;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import io.muserver.ContextHandlerBuilder;
import io.muserver.Method;
import io.muserver.MuServer;
import io.muserver.MuServerBuilder;
import io.muserver.handlers.ResourceHandlerBuilder;
import io.muserver.muswagger.MuOpenApiResource;
import io.muserver.muswagger.MuOpenApiResourceBuilder;
import io.muserver.rest.RestHandlerBuilder;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * extraction-service 入口：Mu Server + JAX-RS + Jackson + OpenAPI/Swagger UI。
 *
 * <p>启动方式：{@code mvn compile exec:java}，端口默认 8080，可用环境变量 PORT 覆盖。</p>
 */
public final class ExtractionApplication {

    private static final Logger log = LoggerFactory.getLogger(ExtractionApplication.class);

    /** 与 pom.xml 里的 swagger-ui.version 保持一致 */
    private static final String SWAGGER_UI_VERSION = "5.36.0";
    private static final String SWAGGER_UI_CLASSPATH = "/META-INF/resources/webjars/swagger-ui/" + SWAGGER_UI_VERSION;

    private static final int DEFAULT_PORT = 8080;

    private ExtractionApplication() {
    }

    public static void main(String[] args) throws Exception {
        MuServer server = start(resolvePort());
        log.info("extraction-service started at {}", server.uri());
        log.info("Swagger UI : {}swagger-ui/", server.uri());
        log.info("OpenAPI    : {}openapi.json", server.uri());
    }

    /** 启动服务器并返回实例（测试里可直接用随机端口） */
    static MuServer start(int port) throws Exception {
        HealthResource healthResource = new HealthResource();
        EchoResource echoResource = new EchoResource();
        ExtractionResource extractionResource = new ExtractionResource(buildExtractionService(LlmConfig.fromEnv()));

        OpenAPI openApi = new OpenAPI().info(new Info()
                .title("extraction-service API")
                .description("基于 LangChain4j 的文档信息抽取服务")
                .version("0.0.1-SNAPSHOT"));

        MuOpenApiResource openApiResource = MuOpenApiResourceBuilder.muOpenApiResource()
                .withOpenApi(openApi)
                .withResources(List.of(healthResource, echoResource, extractionResource))
                .build();

        JacksonJsonProvider jsonProvider = new JacksonJsonProvider();
        RestHandlerBuilder rest = RestHandlerBuilder.restHandler(
                        healthResource, echoResource, extractionResource, openApiResource)
                .addCustomReader(jsonProvider)
                .addCustomWriter(jsonProvider);

        String swaggerIndexHtml = loadClasspathText("/web/swagger-ui/index.html");
        String swaggerInitializerJs = loadClasspathText("/web/swagger-ui/swagger-initializer.js");

        return MuServerBuilder.httpServer()
                .withHttpPort(port)
                .addHandler(Method.GET, "/", (request, response, pathParams) -> response.redirect("/swagger-ui/"))
                .addHandler(rest.build())
                .addHandler(ContextHandlerBuilder.context("/swagger-ui")
                        .addHandler(Method.GET, "/", (request, response, pathParams) -> {
                            response.contentType("text/html; charset=utf-8");
                            response.write(swaggerIndexHtml);
                        })
                        .addHandler(Method.GET, "/index.html", (request, response, pathParams) -> {
                            response.contentType("text/html; charset=utf-8");
                            response.write(swaggerIndexHtml);
                        })
                        .addHandler(Method.GET, "/swagger-initializer.js", (request, response, pathParams) -> {
                            response.contentType("application/javascript; charset=utf-8");
                            response.write(swaggerInitializerJs);
                        })
                        // 其余 swagger-ui 静态资源（js/css/png/...) 由 webjar 提供
                        .addHandler(ResourceHandlerBuilder.classpathHandler(SWAGGER_UI_CLASSPATH).build())
                        .build())
                .start();
    }

    /** 配置了 EXTRACTION_LLM_API_KEY 才构建 ChatModel / Agent；否则返回 null（/api/extract 返回 503） */
    private static ExtractionService buildExtractionService(LlmConfig config) {
        if (!config.isConfigured()) {
            log.warn("LLM 未配置（缺少环境变量 {}），/api/extract 将返回 503", LlmConfig.ENV_API_KEY);
            return null;
        }
        ChatModel chatModel = OpenAiChatModel.builder()
                .baseUrl(config.baseUrl())
                .apiKey(config.apiKey())
                .modelName(config.modelName())
                .timeout(config.timeout())
                .maxRetries(config.maxRetries())
                .build();
        ExtractionAgent agent = AiServices.builder(ExtractionAgent.class)
                .chatModel(chatModel)
                .build();
        log.info("LLM 已配置: baseUrl={}, model={}, timeout={}",
                config.baseUrl(), config.modelName(), config.timeout());
        return new ExtractionService(agent, config.modelName());
    }

    private static int resolvePort() {
        String port = System.getenv("PORT");
        if (port == null || port.isBlank()) {
            return DEFAULT_PORT;
        }
        return Integer.parseInt(port.trim());
    }

    private static String loadClasspathText(String path) {
        try (InputStream in = ExtractionApplication.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Classpath resource not found: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}