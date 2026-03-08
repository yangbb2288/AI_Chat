package top.rjzmsqh.aichat.mapper;

import org.apache.ibatis.annotations.*;
import top.rjzmsqh.aichat.entity.Message;

import java.util.List;

@Mapper
public interface ChatMessageMapper {

    @Insert("INSERT INTO chat_message (id,user_id, message,message_type, create_time) VALUES (#{id},#{userId}, #{message},#{messageType}, NOW())")
    int insert(Message message);
    //按时间排序，越早的越靠前
    @Select("SELECT * FROM chat_message WHERE user_id = #{user_id} ORDER BY create_time ASC")
    List<Message> findByUserId(@Param("user_id") Integer user_id);

    @Delete("DELETE FROM chat_message WHERE user_id = #{user_id}")
    void deleteByUserId(@Param("user_id") Integer user_id);

    @Select("SELECT count(*) FROM chat_message WHERE user_id = #{user_id}")
    int countByUserId(@Param("user_id") Integer user_id);
}


