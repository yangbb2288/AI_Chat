package top.rjzmsqh.aichat.ai;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import top.rjzmsqh.aichat.entity.Message;
import top.rjzmsqh.aichat.mapper.ChatMessageMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
@Slf4j
public class MessageBuffer {
    @Autowired
    private ChatMessageMapper chatMessageMapper;

    private final BlockingQueue<Message> messageQueue = new LinkedBlockingQueue<>();


    public void addMessage(Message message){
        try{
            messageQueue.put(message);
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }
    }

    //每次处理最多100条消息
    public List<Message> drainQueue(){
        List<Message> messages = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Message message = messageQueue.poll();
            if (message == null) {
                break;
            }
            messages.add(message);
        }
        return messages;
    }


    @Scheduled(fixedRate = 1000 * 5) // 5 s，执行100条
    public void flushCache() {
        List<Message> messages = drainQueue();
        for (Message message : messages) {
            chatMessageMapper.insert(message);
        }
    }

    @PreDestroy
    public void shutdown() {
        log.info("应用关闭，开始保存消息队列中的剩余消息...");
        List<Message> remainingMessages = new ArrayList<>();
        Message message;
        while ((message = messageQueue.poll()) != null) {
            remainingMessages.add(message);
        }

        if (!remainingMessages.isEmpty()) {
            for (Message msg : remainingMessages) {
                chatMessageMapper.insert(msg);
            }
            log.info("已保存 {} 条消息到数据库", remainingMessages.size());
        } else {
            log.info("消息队列为空，无需保存");
        }
    }
}
