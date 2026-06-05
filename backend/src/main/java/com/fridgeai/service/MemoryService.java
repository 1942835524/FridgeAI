package com.fridgeai.service;

import com.fridgeai.agent.ClaudeClient;
import com.fridgeai.agent.model.Message;
import com.fridgeai.common.JsonUtil;
import com.fridgeai.entity.UserHealthProfile;
import com.fridgeai.mapper.UserHealthProfileMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class MemoryService {

    @Autowired
    private UserHealthProfileMapper profileMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ClaudeClient claudeClient;

    private static final String MEMORY_CACHE_KEY = "nutri:memory:";
    private static final Duration MEMORY_TTL = Duration.ofDays(30);

    /**
     * 加载用户记忆
     * 先从 Redis 缓存查，缓存未命中查 MySQL
     */
    public UserMemory loadMemory(Long userId) {
        String cacheKey = MEMORY_CACHE_KEY + userId;

        // 1. 尝试从 Redis 加载
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached instanceof UserMemory) {
            return (UserMemory) cached;
        }

        // 2. 从 MySQL 加载
        UserHealthProfile profile = profileMapper.selectById(userId);
        if (profile == null) {
            return UserMemory.empty();
        }

        // 3. 构建记忆对象并缓存
        UserMemory memory = new UserMemory();
        memory.setHealthGoal(profile.getGoal());
        memory.setDailyCalTarget(profile.getDailyCalTarget());
        memory.setFamilySize(profile.getFamilySize());
        memory.setHeightCm(profile.getHeightCm());
        memory.setWeightKg(profile.getWeightKg());

        if (profile.getAllergies() != null) {
            memory.setAllergies(JsonUtil.parseList(profile.getAllergies(), String.class));
        }
        if (profile.getTastePreferences() != null) {
            memory.setTastePreferences(JsonUtil.toMap(profile.getTastePreferences()));
        }

        redisTemplate.opsForValue().set(cacheKey, memory, MEMORY_TTL);
        return memory;
    }

    /**
     * 对话结束后提取并保存用户偏好
     */
    public void extractAndSave(Long userId, List<Message> messages) {
        String dialogue = collectRecentDialogue(messages, 10);
        if (dialogue.length() < 50) return;

        UserMemory existing = loadMemory(userId);

        String prompt = String.format("""
            从以下对话中提取用户的饮食偏好、过敏源、口味偏好。
            返回 JSON 格式：
            {"allergies":[], "taste_preferences":{}, "dietary_habits":""}
            如果没有新信息，返回空 JSON {}

            现有记忆：%s

            对话内容：
            %s
            """, JsonUtil.toJson(existing), dialogue);

        try {
            var response = claudeClient.chat(
                "你是偏好提取助手。只返回JSON，不要其他内容。",
                List.of(Message.user(prompt)),
                List.of()
            );

            String json = response.getTextContent().trim();
            if (json.startsWith("{") && !json.equals("{}")) {
                Map<String, Object> newPref = JsonUtil.toMap(json);
                mergeAndSave(userId, newPref);
                log.info("Extracted and saved memory for user {}", userId);
            }
        } catch (Exception e) {
            log.warn("Failed to extract memory for user {}", userId, e);
        }
    }

    private void mergeAndSave(Long userId, Map<String, Object> newPref) {
        UserHealthProfile profile = profileMapper.selectById(userId);
        if (profile == null) {
            profile = new UserHealthProfile();
            profile.setUserId(userId);
            profile.setGoal("maintain");
            profile.setDailyCalTarget(2000);
            profile.setAllergies(JsonUtil.toJson(newPref.getOrDefault("allergies", List.of())));
            profile.setTastePreferences(JsonUtil.toJson(newPref.getOrDefault("taste_preferences", Map.of())));
            profileMapper.insert(profile);
        } else {
            // 合并偏好
            if (newPref.containsKey("allergies")) {
                profile.setAllergies(JsonUtil.toJson(newPref.get("allergies")));
            }
            if (newPref.containsKey("taste_preferences")) {
                profile.setTastePreferences(JsonUtil.toJson(newPref.get("taste_preferences")));
            }
            profileMapper.updateById(profile);
        }

        // 清除缓存
        redisTemplate.delete(MEMORY_CACHE_KEY + userId);
    }

    private String collectRecentDialogue(List<Message> messages, int count) {
        int start = Math.max(0, messages.size() - count);
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < messages.size(); i++) {
            Message msg = messages.get(i);
            sb.append(msg.getRole()).append(": ");
            msg.getContent().forEach(c -> {
                if ("text".equals(c.getType())) {
                    sb.append(c.getText());
                }
            });
            sb.append("\n");
        }
        return sb.toString();
    }

    @Data
    public static class UserMemory {
        private String healthGoal;
        private Integer dailyCalTarget;
        private Integer familySize;
        private Integer heightCm;
        private java.math.BigDecimal weightKg;
        private List<String> allergies;
        private Map<String, Object> tastePreferences;

        public static UserMemory empty() {
            return new UserMemory();
        }

        public boolean isEmpty() {
            return healthGoal == null && dailyCalTarget == null;
        }
    }
}
