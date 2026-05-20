package com.zhao.mapper;

import com.zhao.pojo.Conversation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * AI对话 Mapper 接口
 */
@Mapper
public interface ConversationMapper {

    /**
     * 插入对话记录
     * @param conversation 对话对象
     */
    void insert(Conversation conversation);

    /**
     * 查找对话的第一轮记录（用于获取所有权和上下文）
     * @param conversationId 对话UUID
     * @return 第一轮对话记录
     */
    Conversation findFirstTurn(@Param("conversationId") String conversationId);

    /**
     * 根据对话UUID获取所有轮次记录
     * @param conversationId 对话UUID
     * @return 对话记录列表，按轮次升序排列
     */
    List<Conversation> findByConversationId(@Param("conversationId") String conversationId);

    /**
     * 结束对话（将该对话ID下所有记录标记为不活跃）
     * @param conversationId 对话UUID
     */
    void deactivateByConversationId(@Param("conversationId") String conversationId);
}
