package io.github.movebrickschi.agent.study.controller;

import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import io.github.movebrickschi.agent.study.assistant.CodeAuditAssistant;
import io.github.movebrickschi.agent.study.tools.CodeAuditTools;

/**
 * MainController
 *
 * @author Liu Chunchi
 */
public class MainController {

    public static void main(String[] args) {
        // 2. 初始化本地 Qwen 2.5
        OllamaChatModel model = OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName("qwen2.5:7b")
                .logRequests(true) // 开启日志，你可以看到 System Message 是如何发给 Ollama 的
                .build();

        // 3. 构建 Agent
        CodeAuditAssistant auditor = AiServices.builder(CodeAuditAssistant.class)
                .chatLanguageModel(model)
                .tools(new CodeAuditTools()) // 别忘了把之前的 PMD 工具类传进来
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .build();

        String systemPrompt = """
                你是一个 Java 代码审计专家，专门识别代码中的潜在 bug 和不规范之处。
                请使用提供的工具对用户提交的 Java 代码片段进行静态分析，并返回详细的审计报告。
                """;
        // 4. 调用
        String result = auditor.audit(systemPrompt, "public void test() { String s = null; s.length(); }");
        System.out.println(result);
    }


}

