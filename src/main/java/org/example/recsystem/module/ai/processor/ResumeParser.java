package org.example.recsystem.module.ai.processor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.example.recsystem.module.ai.client.LlmClient;
import org.example.recsystem.module.ai.client.LlmClientFactory;
import org.example.recsystem.module.ai.dto.response.ParseResultVO;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 简历解析处理器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ResumeParser {
    
    private final LlmClientFactory llmClientFactory;
    
    /**
     * 使用AI解析简历文件
     */
    public ParseResultVO parseFileWithAI(MultipartFile file) {
        try {
            // 1. 提取文本
            String text = extractText(file);
            
            // 2. 构建提示词
            String prompt = buildParsePrompt(text);
            
            // 3. 调用AI解析
            LlmClient llmClient = llmClientFactory.getClient();
            return llmClient.generateAsJson(prompt, ParseResultVO.class);
            
        } catch (Exception e) {
            log.error("AI解析简历失败", e);
            throw new RuntimeException("AI解析失败", e);
        }
    }
    
    /**
     * 提取文本内容
     */
    private String extractText(MultipartFile file) throws Exception {
        String contentType = file.getContentType();
        
        if (contentType != null && contentType.contains("pdf")) {
            return extractFromPdf(file.getInputStream());
        } else if (contentType != null && contentType.contains("word") 
                || contentType != null && contentType.contains("officedocument")) {
            return extractFromWord(file.getInputStream());
        } else {
            throw new IllegalArgumentException("不支持的文件格式: " + contentType);
        }
    }
    
    /**
     * 从PDF提取文本
     */
    private String extractFromPdf(InputStream inputStream) throws Exception {
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }
    
    /**
     * 从Word提取文本
     */
    private String extractFromWord(InputStream inputStream) throws Exception {
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            StringBuilder text = new StringBuilder();
            document.getParagraphs().forEach(para -> 
                text.append(para.getText()).append("\n")
            );
            return text.toString();
        }
    }
    
    /**
     * 构建解析提示词
     */
    private String buildParsePrompt(String resumeText) {
        return String.format(
            "你是一个专业的简历解析AI。请从以下简历文本中提取结构化信息，并以JSON格式返回。\n\n" +
            "要求：\n" +
            "1. 提取姓名、电话、邮箱、城市等基本信息\n" +
            "2. 提取教育经历列表\n" +
            "3. 提取工作经历列表\n" +
            "4. 提取项目经历列表\n" +
            "5. 提取技能清单\n" +
            "6. 如果某些信息不存在，对应字段返回null\n" +
            "7. 只返回JSON，不要其他内容\n\n" +
            "JSON格式示例：\n" +
            "{\n" +
            "  \"name\": \"张三\",\n" +
            "  \"phone\": \"13800138000\",\n" +
            "  \"email\": \"zhangsan@example.com\",\n" +
            "  \"city\": \"北京\",\n" +
            "  \"educations\": [\n" +
            "    {\n" +
            "      \"school\": \"北京大学\",\n" +
            "      \"major\": \"计算机科学与技术\",\n" +
            "      \"degree\": \"本科\",\n" +
            "      \"startDate\": \"2015-09\",\n" +
            "      \"endDate\": \"2019-06\"\n" +
            "    }\n" +
            "  ],\n" +
            "  \"workExperiences\": [],\n" +
            "  \"projects\": [],\n" +
            "  \"skills\": []\n" +
            "}\n\n" +
            "简历文本：\n%s",
            resumeText
        );
    }
}
