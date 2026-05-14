package org.example.recsystem.module.resume.parser;

import java.io.InputStream;

/**
 * 简历解析器接口
 */
public interface ResumeParser {
    
    /**
     * 解析简历文件，提取文本内容
     *
     * @param inputStream 文件输入流
     * @return 提取的文本内容
     */
    String parseText(InputStream inputStream);
    
    /**
     * 从文本中提取手机号
     *
     * @param text 文本内容
     * @return 手机号
     */
    String extractPhone(String text);
    
    /**
     * 从文本中提取邮箱
     *
     * @param text 文本内容
     * @return 邮箱地址
     */
    String extractEmail(String text);
    
    /**
     * 从文本中提取姓名
     *
     * @param text 文本内容
     * @return 姓名
     */
    String extractName(String text);
}
