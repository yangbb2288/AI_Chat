-- 创建聊天消息表
CREATE TABLE IF NOT EXISTS chat_message (
    id VARCHAR(36) PRIMARY KEY COMMENT '主键 ID(UUID)',
    user_id INTEGER NOT NULL COMMENT '用户 ID',
    message TEXT NOT NULL COMMENT '消息内容',
    message_type VARCHAR(255) NOT NULL COMMENT '消息类型',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天消息表';


