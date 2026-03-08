package top.rjzmsqh.aichat.ai;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import top.rjzmsqh.aichat.entity.Message;
import top.rjzmsqh.aichat.mapper.ChatMessageMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class MysqlChatMemoryStore implements ChatMemoryStore {

    @Autowired
    private ChatMessageMapper chatMessageMapper;

    @Autowired
    private MessageBuffer messageBuffer;

    private final Map<Object, List<ChatMessage>> inMemoryCache = new ConcurrentHashMap<>();

    private final Map<Object, List<Message>> messageCache = new ConcurrentHashMap<>();


    @Override
    public List<ChatMessage> getMessages(Object userId) {
        try{
            if(inMemoryCache.containsKey(userId)){
                return inMemoryCache.get(userId);
            }else {
                List<Message> messages = chatMessageMapper.findByUserId((Integer) userId);
                if(messages==null||messages.isEmpty()){
                    messageCache.put(userId, new ArrayList<>());
                    return new ArrayList<>();
                }
                messageCache.put(userId, messages);
                List<ChatMessage> chatMessages = new ArrayList<>();
                for (Message message : messages) {
                    if(message.getMessageType()==null)message.setMessageType("SYSTEM");
                    ChatMessage chatMessage = convertToChatMessage(message);
                    chatMessages.add(chatMessage);
                }
                inMemoryCache.put(userId, chatMessages);
                return chatMessages;
            }
        }catch (Exception e){
            log.error("获取会话失败:{}",e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public void updateMessages(Object userId, List<ChatMessage> messages) {
        try{
            inMemoryCache.put(userId, messages);
            int previousCount = chatMessageMapper.countByUserId((Integer) userId);
            int currentCount = messages.size();
            if (currentCount <= previousCount)return;
            Message message = Message.builder()
                    .id(UUID.randomUUID().toString())//uuid字符串
                    .userId((Integer) userId)
                    .message(extractText(messages.get(messages.size() - 1)))
                    .messageType(getMessageType(messages.get(messages.size() - 1)))
                    .createTime(LocalDateTime.now())
                    .build();
            if(!message.getMessageType().equals("SYSTEM")&&message.getMessage()!=null){
                messageCache.getOrDefault(userId, new ArrayList<>()).add(message);
                messageBuffer.addMessage(message);
            }
            log.info("Saved new message to buffer for userId: {}", userId);
        }catch (Exception e){
            log.error("更新会话失败:{}",e.getMessage());
        }
    }

    @Override
    public void deleteMessages(Object userId) {
        try{
            inMemoryCache.remove(userId);
            messageCache.remove(userId);
            chatMessageMapper.deleteByUserId((Integer) userId);
        }catch (Exception e){
            log.error("删除会话失败:{}",e.getMessage());
        }
    }

    public List<Message> getMessageByUserId(Integer userId){
        if(messageCache.containsKey(userId)){
            //返回用户信息列表
            return messageCache.get(userId);
        }else{
            throw new RuntimeException("用户不存在");
        }
    }
    private String extractText(ChatMessage message) {
        if (message instanceof UserMessage userMessage) {
            return userMessage.singleText();
        } else if (message instanceof AiMessage aiMessage) {
            return aiMessage.text();
        } else if (message instanceof SystemMessage systemMessage) {
            return systemMessage.text();
        }
        return message.toString();
    }

    private ChatMessage convertToChatMessage(Message message) {
        return switch (message.getMessageType()) {
            case "USER" -> new UserMessage(message.getMessage());
            case "AI" -> new AiMessage(message.getMessage());
            default -> new SystemMessage(message.getMessage());
        };
    }
    private String getMessageType(ChatMessage message) {
        if (message instanceof UserMessage) {
            return "USER";
        } else if (message instanceof AiMessage) {
            return "AI";
        } else{
            return "SYSTEM";
        }
    }
}

