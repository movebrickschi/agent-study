package io.github.movebrickschi.agent.study.agents;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import io.github.movebrickschi.agent.study.assistant.SqlDiagnosticAssistant;
import io.github.movebrickschi.agent.study.config.OllamaModelFactory;
import io.github.movebrickschi.agent.study.tools.SqlOptimizationTools;

/**
 * SqlAgent
 *
 * @author Liu Chunchi
 */
public class SqlAgent {
    public static void main(String[] args) {
        // 1. 初始化 Ollama Qwen 2.5
        ChatLanguageModel model = OllamaModelFactory.createDefault();

        // 2. 创建 Agent
        SqlDiagnosticAssistant assistant = AiServices.builder(SqlDiagnosticAssistant.class)
                .chatLanguageModel(model)
                .tools(new SqlOptimizationTools())
                .build();

        // 3. 传入一个慢查询进行测试
        String slowSql = "SELECT * FROM `workflow_apps` where uid='u-l8mgdy8n34jtpgh9dn9uz43e'";

        System.out.println(">>> 正在分析 SQL，请稍候...\n");
        String systemPrompt = """
                你是一个精通 MySQL 性能调优的 DBA 专家。
                当用户提供一个 SQL 语句时，请按以下步骤操作：
                1. 识别 SQL 中涉及的所有表名。
                2. 调用 'getTableSchema' 获取这些表的结构和索引。
                3. 调用 'getExplainPlan' 获取该 SQL 的执行计划。
                4. 分析执行计划（注意是否存在 Full Table Scan, Using temporary, Using filesort 等问题）。
                5. 综合表结构，给出优化建议：
                   - 是否需要增加索引？（说明在哪一列增加，为什么）
                   - SQL 语句是否需要改写？（给出改写后的 SQL）
                   - 是否存在其他性能隐患？
                请用专业、简洁的中文字符输出结果。
                """;
        String advice = assistant.analyze(systemPrompt, slowSql);

        System.out.println("--- DBA 优化建议 ---");
        System.out.println(advice);
    }
}
