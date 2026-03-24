package com.shanyangcode.infintechatagent.ai;

import com.shanyangcode.infintechatagent.config.ChatMemoryConfig;
import com.shanyangcode.infintechatagent.memory.CompressibleChatMemory;
import com.shanyangcode.infintechatagent.memory.TokenCountChatMemoryCompressor;
import com.shanyangcode.infintechatagent.tool.EmailTool;
import com.shanyangcode.infintechatagent.tool.RagTool;
import com.shanyangcode.infintechatagent.tool.TimeTool;
import dev.langchain4j.community.store.memory.chat.redis.RedisChatMemoryStore;
import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;

@Configuration
public class AiChatService {

    @Resource
    private ChatModel chatModel;

    @Autowired(required = false)  // 修改这里：告诉 Spring 找不到这个 Bean 也没关系
    private McpToolProvider mcpToolProvider;

    @Resource
    private RedisChatMemoryStore redisChatMemoryStore;

    @Resource
    private TokenCountChatMemoryCompressor compressor;

    @Resource
    private ChatMemoryConfig chatMemoryConfig;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private ContentRetriever contentRetriever;

    @Resource
    private RagTool ragTool;

    @Resource
    private EmailTool emailTool;

    @Resource
    private StreamingChatModel streamingChatModel;

    @Bean
    public AiChat aiChat() {

        return AiServices.builder(AiChat.class)
                .chatModel(chatModel)
                .streamingChatModel(streamingChatModel)
                .contentRetriever(contentRetriever)

                .chatMemoryProvider(memoryId -> new CompressibleChatMemory(
                        memoryId,
                        redisChatMemoryStore,
                        compressor,
                        chatMemoryConfig.getMaxMessages(),
                        chatMemoryConfig.getCompression().getTokenThreshold(),
                        chatMemoryConfig.getCompression().getFallbackRecentRounds(),
                        redisTemplate,
                        chatMemoryConfig.getRedis().getLock().getExpireSeconds(),
                        chatMemoryConfig.getRedis().getLock().getRetryTimes(),
                        chatMemoryConfig.getRedis().getLock().getRetryIntervalMs()
                ))
                .tools(new TimeTool(), ragTool, emailTool)
                .toolProvider(mcpToolProvider)
                .build();
    }

}