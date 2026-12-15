package dev.bayjf.extraction.resource;

import dev.bayjf.extraction.model.HealthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.time.Instant;

@Path("/api/health")
@Tag(name = "Health", description = "健康检查")
public class HealthResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "健康检查", description = "返回服务运行状态")
    public HealthResponse health() {
        return new HealthResponse("UP", "extraction-service", Instant.now().toString());
    }
}