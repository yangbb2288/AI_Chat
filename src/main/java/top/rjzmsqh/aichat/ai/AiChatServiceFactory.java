package top.rjzmsqh.aichat.ai;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.tool.ToolProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiChatServiceFactory {
    @Autowired
    private ChatModel chatModel;

    @Autowired
    private MysqlChatMemoryStore mysqlChatMemoryStore;  // MySQL 会话存储

    @Autowired
    private ContentRetriever contentRetriever;

    @Autowired
    private StreamingChatModel streamingChatModel;

    @Autowired
    private ToolProvider toolProvider;

    @Bean
    public AiChatService aiChatService() {
        return AiServices.builder(AiChatService.class)
                .chatModel(chatModel)
                .streamingChatModel(streamingChatModel)// 流式模型
                .chatMemoryProvider(userId -> MessageWindowChatMemory
                        .builder()
                        .id(userId)
                        .chatMemoryStore(mysqlChatMemoryStore)  // 自定义 MySQL 存储
                        .maxMessages(100)  // 每个会话最大消息数
                        .build()
                )
                .contentRetriever(contentRetriever)
                .toolProvider(toolProvider)// mcp工具
                .build();
    }
}
