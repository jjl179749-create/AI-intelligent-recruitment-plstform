package org.example.recsystem.module.resume.parser;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PDF简历解析器
 */
@Slf4j
@Component
public class PdfResumeParser implements ResumeParser {
    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "(?:(?:\\+|00)86)?1[3-9]\\d{9}"
    );
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"
    );
    
    @Override
    public String parseText(InputStream inputStream) {
        log.info("开始解析PDF文件");
        
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            
            log.info("PDF解析成功，提取文本长度: {}", text.length());
            return text;
            
        } catch (Exception e) {
            log.error("PDF解析失败", e);
            throw new RuntimeException("PDF文件解析失败: " + e.getMessage());
        }
    }
    
    @Override
    public String extractPhone(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        
        Matcher matcher = PHONE_PATTERN.matcher(text);
        if (matcher.find()) {
            String phone = matcher.group();
            log.info("从PDF中提取到手机号: {}", phone);
            return phone;
        }
        
        log.warn("未从PDF中提取到手机号");
        return null;
    }
    
    @Override
    public String extractEmail(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        
        Matcher matcher = EMAIL_PATTERN.matcher(text);
        if (matcher.find()) {
            String email = matcher.group();
            log.info("从PDF中提取到邮箱: {}", email);
            return email;
        }
        
        log.warn("未从PDF中提取到邮箱");
        return null;
    }
    
    @Override
    public String extractName(String text) {
        // TODO: 简单的姓名提取逻辑，实际项目中应该使用更智能的方式
        // 这里只是示例，返回null，让前端手动填写
        log.warn("PDF姓名提取功能待实现，建议用户手动填写");
        return null;
    }
}
