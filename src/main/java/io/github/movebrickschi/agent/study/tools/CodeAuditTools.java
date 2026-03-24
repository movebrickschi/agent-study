package io.github.movebrickschi.agent.study.tools;

import dev.langchain4j.agent.tool.Tool;
import net.sourceforge.pmd.PMDConfiguration;
import net.sourceforge.pmd.PmdAnalysis;
import net.sourceforge.pmd.reporting.Report;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;

/**
 * CodeAuditTools
 *
 * @author Liu Chunchi
 */
public class CodeAuditTools {

    @Tool("运行静态代码扫描，识别Java代码中的bug和不规范之处")
    public String runStaticAnalysis(String codeSnippet) {
        try {
            // 1. 将代码写入临时文件（PMD需要读取文件）
            Path tempFile = Files.createTempFile("audit-", ".java");
            Files.writeString(tempFile, codeSnippet);

            // 2. 配置 PMD (使用内置的快速启动规则集)
            PMDConfiguration config = new PMDConfiguration();
            config.addRuleSet("rulesets/java/quickstart.xml");
            config.setInputFilePath(tempFile);

            // 3. 执行扫描并获取结果
            try (PmdAnalysis pmd = PmdAnalysis.create(config)) {
                Report report = pmd.performAnalysisAndCollectReport();
                if (report.getViolations().isEmpty()) {
                    return "未发现明显的静态扫描问题。";
                }
                // 格式化违规信息返回给 AI
                return report.getViolations().stream()
                        .map(v -> String.format("行 %d: [%s] %s", v.getBeginLine(), v.getRule().getName(),
                                v.getDescription()))
                        .collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            return "分析失败: " + e.getMessage();
        }

    }


}
