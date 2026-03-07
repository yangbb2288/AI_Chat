//package top.rjzmsqh.aichat.ai;
//
//import dev.langchain4j.data.message.AiMessage;
//import dev.langchain4j.data.message.SystemMessage;
//import dev.langchain4j.data.message.UserMessage;
//import dev.langchain4j.model.chat.ChatModel;
//import dev.langchain4j.model.chat.response.ChatResponse;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//@Service
//@Slf4j
//public class AiChat {
//
//    @Autowired
//    private ChatModel chatModel;
//    public String chat(String message) {
//        SystemMessage systemMessage = SystemMessage.from("You are a helpful assistant.");
//        UserMessage userMessage = UserMessage.from(message);
//        ChatResponse response = chatModel.chat(systemMessage,userMessage);
//        AiMessage aiMessage = response.aiMessage();
//        log.info("aiMessage: {}", aiMessage.toString());
//        return aiMessage.text();
//    }
//
//    public String chatWithImg(UserMessage userMessage){
//        ChatResponse response = chatModel.chat(userMessage);
//        AiMessage aiMessage = response.aiMessage();
//        log.info("aiMessage: {}", aiMessage.toString());
//        return aiMessage.text();
//    }
//}
