package top.rjzmsqh.aichat.ai.mcp;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.mcp.client.DefaultMcpClient;
import dev.langchain4j.mcp.client.McpClient;
import dev.langchain4j.mcp.client.transport.McpTransport;
import dev.langchain4j.mcp.client.transport.stdio.StdioMcpTransport;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Configuration
@Slf4j
@Data
@ConfigurationProperties(prefix = "mcp")
public class McpConfig {

    private Map<String, ServerConfig> servers;

    @Data
    public static class ServerConfig {
        private String command;
        private List<String> args;
    }

    @Bean
    public McpToolProvider mcpToolProvider() {
        if (servers == null || servers.isEmpty()) {
            log.warn("No MCP servers configured");
            return McpToolProvider.builder().build();
        }

        try {
            ServerConfig timeServer = servers.get("time");

            List<String> fullCommand = new ArrayList<>();
            fullCommand.add(timeServer.getCommand());
            if (timeServer.getArgs() != null) {
                fullCommand.addAll(timeServer.getArgs());
            }

            McpTransport transport = new StdioMcpTransport.Builder()
                    .command(fullCommand)
                    .build();

            McpClient mcpClient = new DefaultMcpClient.Builder()
                    .transport(transport)
                    .build();
            log.info("MCP server started");
            return McpToolProvider.builder()
                    .mcpClients(mcpClient)
                    .build();
        } catch (Exception e) {
            log.error("McpConfig error:{}", e.getMessage());
            throw new RuntimeException(e);
        }
    }
}


