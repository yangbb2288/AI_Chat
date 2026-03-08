package top.rjzmsqh.aichat.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import top.rjzmsqh.aichat.ai.AiChatService;
import top.rjzmsqh.aichat.ai.MysqlChatMemoryStore;
import top.rjzmsqh.aichat.entity.Message;
import top.rjzmsqh.aichat.entity.Result;

@Slf4j
@RestController
@RequestMapping("/ai")
public class ChatController {

    @Autowired
    private AiChatService aiChatService;

    @Autowired
    private MysqlChatMemoryStore mysqlChatMemoryStore;


    @GetMapping("/chat")
    public Flux<ServerSentEvent<String>> chat(@RequestParam("userId") Integer userId, @RequestParam("text") String message) {
        return aiChatService.chatWithStreaming(userId, message)
                .map(text -> ServerSentEvent.<String>builder()
                        .data(text)
                        .build());
    }
}
