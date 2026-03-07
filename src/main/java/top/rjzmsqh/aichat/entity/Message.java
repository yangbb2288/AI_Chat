package top.rjzmsqh.aichat.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    // id
    private String id;
    // 用户id
    private Integer userId;
    // 消息
    private String message;
    // 消息类型
    private String messageType;
    // 创建时间
    private LocalDateTime createTime;
}
