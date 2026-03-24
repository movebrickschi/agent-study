package io.github.movebrickschi.agent.study.agents;

import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.service.AiServices;
import io.github.movebrickschi.agent.study.assistant.CodeAuditAssistant;
import io.github.movebrickschi.agent.study.tools.CodeAuditTools;

import java.time.Duration;

public class OllamaQwenAuditAgent {

    public static void main(String[] args) {

        // 1. 初始化 Ollama 上的 Qwen 2.5 模型
        ChatLanguageModel model = OllamaChatModel.builder()
                .baseUrl("http://localhost:11434") // Ollama 默认地址
                .modelName("qwen2.5:7b")             // 对应你 ollama pull 的模型名称
                .temperature(0.0)                  // 审计任务建议设为 0，保证结果确定性
                .timeout(Duration.ofMinutes(2))    // 本地推理可能较慢，建议延长超时时间
                .build();

        // 2. 绑定工具类和助手接口
        CodeAuditAssistant assistant = AiServices.builder(CodeAuditAssistant.class)
                .chatLanguageModel(model)
                .tools(new CodeAuditTools())       // 注入 PMD 工具类
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .build();

        // 3. 测试一段“有毒”的代码
        String codeToAudit = """
                public class DBUtil {
                    public void execute(String sql) throws Exception {
                        // 风险点：使用了原生 JDBC 且没有关闭 Connection，且存在 SQL 注入隐患
                        Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/db", "user", "pass");
                        Statement stmt = conn.createStatement();
                        stmt.execute(sql);
                    }
                }
                """;

        String systemPrompt = """
                你是一个 Java 代码审计专家，专门识别代码中的潜在 bug 和不规范之处。
                请使用提供的工具对用户提交的 Java 代码片段进行静态分析，并返回详细的审计报告。
                """;

        System.out.println(">>> 正在启动本地 Qwen 2.5 审计代理...");
        String report = assistant.audit(systemPrompt, codeToAudit);
        System.out.println("\n--- 审计报告 ---");
        System.out.println(report);
    }
}