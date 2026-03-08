package top.rjzmsqh.aichat.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import jdk.javadoc.doclet.Reporter;
import reactor.core.publisher.Flux;

import java.util.List;

public interface AiChatService {

    @SystemMessage(fromResource = "system-prompt.txt")
    String chat(@MemoryId Integer userId, @UserMessage String message);

    @SystemMessage(fromResource = "system-prompt.txt")
    Flux<String> chatWithStreaming(@MemoryId Integer userId, @UserMessage String message);

}
