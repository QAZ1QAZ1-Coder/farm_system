package com.example.mapper;

import com.example.entity.Message;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface MessageMapper {

    int insert(Message message);

    int insertBatch(List<Message> messages);

    @Update("update message set is_deleted = 1 where id = #{id}")
    int deleteById(Integer id);

    int updateById(Message message);

    @Select("select * from message where id = #{id} and is_deleted = 0")
    Message selectById(Integer id);

    List<Message> selectAll(Message message);

    @Update("update message set is_read = 1 where id = #{id} and is_deleted = 0")
    int markAsRead(Integer id);

    @Update("update message set is_read = 1 where receiver_id = #{receiverId} and receiver_type = #{receiverType} and is_deleted = 0")
    int markAllAsRead(@Param("receiverId") Integer receiverId, @Param("receiverType") String receiverType);

    @Select("select count(*) from message where receiver_id = #{receiverId} and receiver_type = #{receiverType} and is_read = 0 and is_deleted = 0")
    int countUnread(@Param("receiverId") Integer receiverId, @Param("receiverType") String receiverType);

    List<Message> selectAnnouncements(@Param("receiverType") String receiverType);

    @Select("select count(*) from message where receiver_id = #{receiverId} and receiver_type = #{receiverType} and type = #{type} and is_read = 0 and is_deleted = 0")
    int countUnreadByType(@Param("receiverId") Integer receiverId, @Param("receiverType") String receiverType,
            @Param("type") String type);
}
