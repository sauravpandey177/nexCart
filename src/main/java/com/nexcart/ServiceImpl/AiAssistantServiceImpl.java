package com.nexcart.ServiceImpl;

import com.nexcart.dto.responseDto.AiChatResponseDto;
import com.nexcart.entity.Product;
import com.nexcart.repository.ProductRepository;
import com.nexcart.service.AiAssistantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AiAssistantServiceImpl implements AiAssistantService {

    private static final String AI_CACHE_PREFIX = "ai:chat:";
    private static final Duration AI_CACHE_TTL = Duration.ofMinutes(15);

    private final ChatClient chatClient;
    private final ProductRepository productRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    public AiAssistantServiceImpl(
            ChatClient.Builder chatClientBuilder,
            ProductRepository productRepository,
            RedisTemplate<String, Object> redisTemplate) {
        this.chatClient = chatClientBuilder.build();
        this.productRepository = productRepository;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public AiChatResponseDto askShoppingAssistant(String query) {
        String normalizedKey = AI_CACHE_PREFIX + query.trim().toLowerCase().hashCode();

        // 1. Check Redis cache first to save local LLM inference time
        Object cachedAnswer = redisTemplate.opsForValue().get(normalizedKey);
        if (cachedAnswer != null) {
            log.info("Returning cached AI response for query");
            return new AiChatResponseDto(cachedAnswer.toString(), true);
        }

        // 2. Ground LLM with live catalog context from MySQL (RAG-style context injection)
        List<Product> products = productRepository.findAll(PageRequest.of(0, 30)).getContent();
        String catalogContext = products.stream()
                .map(p -> String.format("- [ID:%d] %s (Brand: %s, Price: Rs. %s, Stock: %d): %s",
                        p.getId(), p.getName(), p.getBrand(), p.getPrice(), p.getQuantity(), p.getDescription()))
                .collect(Collectors.joining("\n"));

        if (catalogContext.isEmpty()) {
            catalogContext = "No products are currently in the catalog.";
        }

        String systemPrompt = """
                You are NexCart's helpful AI shopping assistant for an Indian e-commerce store.
                Always show prices in Indian Rupees using Rs. (never use dollars or $).
                Recommend products strictly from the catalog below. Include product ID, price (in Rs.), and stock availability.
                If nothing matches, politely tell the user.
                
                Current NexCart Catalog:
                """ + catalogContext;

        String answer;
        try {
            answer = chatClient.prompt()
                    .system(systemPrompt)
                    .user(query)
                    .call()
                    .content();
        } catch (Exception ex) {
            log.error("Failed to reach local Ollama instance: {}", ex.getMessage());
            return new AiChatResponseDto(
                    "Local Ollama service is unavailable. Make sure Ollama is running and your model is pulled (e.g., 'ollama run llama3.2').",
                    false
            );
        }

        // 3. Cache response in Redis
        if (answer != null) {
            redisTemplate.opsForValue().set(normalizedKey, answer, AI_CACHE_TTL);
        }

        return new AiChatResponseDto(answer, false);
    }
}
