package io.github.movebrickschi.agent.study.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;

import java.time.Duration;

/**
 * 公共 Ollama 模型工厂，统一管理模型配置
 */
public class OllamaModelFactory {

    private static final String BASE_URL = "http://localhost:11434";
    private static final String MODEL_NAME = "qwen2.5:7b";

    public static ChatLanguageModel createDefault() {
        return OllamaChatModel.builder()
                .baseUrl(BASE_URL)
                .modelName(MODEL_NAME)
                .temperature(0.0)
                .timeout(Duration.ofMinutes(2))
                .build();
    }

    public static ChatLanguageModel createWithLog() {
        return OllamaChatModel.builder()
                .baseUrl(BASE_URL)
                .modelName(MODEL_NAME)
                .temperature(0.0)
                .timeout(Duration.ofMinutes(2))
                .logRequests(true)
                .build();
    }
}
