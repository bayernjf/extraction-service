package dev.bayjf.extraction.resource;

import dev.bayjf.extraction.model.EchoRequest;
import dev.bayjf.extraction.model.EchoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.time.Instant;

@Path("/api/echo")
@Tag(name = "Debug", description = "调试接口")
public class EchoResource {

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "JSON 回显", description = "验证 Jackson 的请求体反序列化与响应序列化")
    public EchoResponse echo(EchoRequest request) {
        String message = request == null ? null : request.message();
        return new EchoResponse(message, Instant.now().toString());
    }
}