package top.rjzmsqh.aichat.controller;

import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.service.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import top.rjzmsqh.aichat.ai.AiChatService;

@RestController
@RequestMapping("/ai")
public class ChatController {

    @Autowired
    private AiChatService aiChatService;

    @GetMapping("/chat")
    public String chat(@RequestParam("userId") Integer userId, @RequestParam("text") String message) {
        return aiChatService.chat(userId,message);
    }
}
