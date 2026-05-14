package org.example.recsystem.module.ai.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.ai.client.LlmClient;
import org.example.recsystem.module.ai.client.LlmClientFactory;
import org.example.recsystem.module.ai.dto.response.ParseResultVO;
import org.example.recsystem.module.ai.entity.AiParseLog;
import org.example.recsystem.module.ai.mapper.AiParseLogMapper;
import org.example.recsystem.module.ai.processor.ResumeParser;
import org.example.recsystem.module.ai.quota.QuotaManager;
import org.example.recsystem.module.ai.service.AiParseService;
import org.example.recsystem.module.mq.model.MessagePayload;
import org.example.recsystem.module.mq.producer.MessageProducer;
import org.example.recsystem.module.resume.entity.Resume;
import org.example.recsystem.module.resume.entity.ResumeEducation;
import org.example.recsystem.module.resume.entity.ResumeProject;
import org.example.recsystem.module.resume.entity.ResumeSkill;
import org.example.recsystem.module.resume.entity.ResumeWorkExperience;
import org.example.recsystem.module.resume.mapper.ResumeMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * AI解析服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiParseServiceImpl implements AiParseService {
    
    private final AiParseLogMapper parseLogMapper;
    private final LlmClientFactory llmClientFactory;
    private final ResumeParser resumeParser;
    private final QuotaManager quotaManager;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final ResumeMapper resumeMapper;
    private final MessageProducer messageProducer; // RabbitMQ 生产者
    
    private static final String PARSE_RESULT_CACHE_KEY = "ai:parse:result:";
    
    @Override
    public CompletableFuture<Long> parseResumeAsync(Long resumeId, Long userId) {
        // 1. 创建解析日志
        AiParseLog parseLog = new AiParseLog();
        parseLog.setResumeId(resumeId);
        parseLog.setUserId(userId);
        parseLog.setParseStatus(1); // 解析中
        parseLog.setCreatedAt(LocalDateTime.now());
        
        parseLogMapper.insert(parseLog);
        final Long logId = parseLog.getId();
        
        // 2. 发送 RabbitMQ 消息（异步解析）
        try {
            MessagePayload payload = MessagePayload.builder()
                    .taskType("RESUME_PARSE")
                    .data(java.util.Map.of(
                            "resumeId", resumeId,
                            "userId", userId,
                            "logId", logId
                    ))
                    .build();
            
            String taskId = messageProducer.sendMessage(payload);
            log.info("简历解析消息发送成功 - taskId: {}, logId: {}, resumeId: {}", 
                    taskId, logId, resumeId);
            
        } catch (Exception e) {
            log.error("简历解析消息发送失败 - logId: {}, resumeId: {}", logId, resumeId, e);
            
            // 更新为失败状态
            parseLog.setParseStatus(3);
            parseLog.setErrorMessage("消息发送失败: " + e.getMessage());
            parseLog.setUpdatedAt(LocalDateTime.now());
            parseLogMapper.updateById(parseLog);
            
            throw new BusinessException("简历解析消息发送失败: " + e.getMessage());
        }
        
        // 立即返回日志ID
        return CompletableFuture.completedFuture(logId);
    }
    
    @Override
    public ParseResultVO parseResumeSync(MultipartFile file, Long userId) {
        try {
            LlmClient llmClient = llmClientFactory.getClient();
            
            // 2. 执行解析
            long startTime = System.currentTimeMillis();
            ParseResultVO result = resumeParser.parseFileWithAI(file);
            long duration = System.currentTimeMillis() - startTime;
            
            // 3. 创建日志
            AiParseLog parseLog = new AiParseLog();
            parseLog.setResumeId(0L);
            parseLog.setUserId(userId);
            parseLog.setParseStatus(2);
            parseLog.setModelName(llmClient.getClass().getSimpleName());
            parseLog.setTokenUsage(llmClient.getTokenUsage());
            parseLog.setDuration((int) duration);
            
            parseLogMapper.insert(parseLog);
            
            // 4. 更新配额（已禁用）
            // quotaManager.incrementUsage(userId, "parse");
            
            return result;
            
        } catch (Exception e) {
            log.error("简历解析失败", e);
            throw new BusinessException("简历解析失败: " + e.getMessage());
        }
    }
    
    @Override
    public ParseResultVO getParseResult(Long logId) {
        // 1. 从缓存获取
        String cacheKey = PARSE_RESULT_CACHE_KEY + logId;
        ParseResultVO cached = (ParseResultVO) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached;
        }
        
        // 2. 从数据库获取
        AiParseLog parseLog = parseLogMapper.selectById(logId);
        if (parseLog == null) {
            throw new BusinessException("解析记录不存在");
        }
        
        if (parseLog.getParseStatus() == 1) {
            throw new BusinessException("解析进行中，请稍后再试");
        }
        
        if (parseLog.getParseStatus() == 3) {
            throw new BusinessException("解析失败: " + parseLog.getErrorMessage());
        }
        
        try {
            ParseResultVO result = objectMapper.readValue(
                parseLog.getParsedData(), ParseResultVO.class);
            
            // 缓存
            redisTemplate.opsForValue().set(cacheKey, result, 24, TimeUnit.HOURS);
            
            return result;
            
        } catch (Exception e) {
            throw new BusinessException("解析结果数据异常");
        }
    }
    
    @Override
    public CompletableFuture<Long> reparseResume(Long resumeId, Long userId) {
        return parseResumeAsync(resumeId, userId);
    }
    
    /**
     * 构建解析提示词
     */
    private String buildParsePrompt(String resumeText) {
        return "你是一个专业的简历解析AI。请从以下简历文本中提取结构化信息，并以JSON格式返回。\n\n" +
            "要求：\n" +
            "1. 提取姓名、电话、邮箱、城市等基本信息\n" +
            "2. 提取教育经历列表\n" +
            "3. 提取工作经历列表\n" +
            "4. 提取项目经历列表\n" +
            "5. 提取技能清单\n" +
            "6. 如果某些信息不存在，对应字段返回null或空数组\n" +
            "7. 只返回JSON，不要其他内容\n" +
            "8. 所有字段名使用下划线命名（snake_case）\n\n" +
            "JSON格式示例：\n" +
            "{\n" +
            "  \"name\": \"张三\",\n" +
            "  \"phone\": \"13800138000\",\n" +
            "  \"email\": \"zhangsan@example.com\",\n" +
            "  \"city\": \"北京\",\n" +
            "  \"educations\": [{\n" +
            "    \"school\": \"北京大学\",\n" +
            "    \"major\": \"计算机科学与技术\",\n" +
            "    \"degree\": \"本科\",\n" +
            "    \"start_date\": \"2015-09\",\n" +
            "    \"end_date\": \"2019-06\",\n" +
            "    \"gpa\": \"3.8\"\n" +
            "  }],\n" +
            "  \"work_experiences\": [{\n" +
            "    \"company\": \"某科技公司\",\n" +
            "    \"position\": \"Java开发工程师\",\n" +
            "    \"department\": \"技术部\",\n" +
            "    \"start_date\": \"2019-07\",\n" +
            "    \"end_date\": \"至今\",\n" +
            "    \"work_content\": \"负责后端开发\",\n" +
            "    \"achievements\": \"完成某某项目\"\n" +
            "  }],\n" +
            "  \"projects\": [{\n" +
            "    \"project_name\": \"某某系统\",\n" +
            "    \"role\": \"后端开发\",\n" +
            "    \"tech_stack\": \"Java, Spring Boot\",\n" +
            "    \"description\": \"项目描述\",\n" +
            "    \"achievements\": \"项目成果\"\n" +
            "  }],\n" +
            "  \"skills\": [{\n" +
            "    \"skill_name\": \"Java\",\n" +
            "    \"category\": \"编程语言\",\n" +
            "    \"proficiency\": 85\n" +
            "  }]\n" +
            "}\n\n" +
            "简历文本：\n" + resumeText;
    }
    
    /**
     * 将简历对象转换为文本
     */
    private String buildResumeText(Resume resume) {
        StringBuilder sb = new StringBuilder();
        
        // 基本信息
        sb.append("【基本信息】\n");
        if (resume.getRealName() != null) sb.append("姓名：").append(resume.getRealName()).append("\n");
        if (resume.getPhone() != null) sb.append("电话：").append(resume.getPhone()).append("\n");
        if (resume.getEmail() != null) sb.append("邮箱：").append(resume.getEmail()).append("\n");
        if (resume.getCity() != null) sb.append("城市：").append(resume.getCity()).append("\n");
        if (resume.getGender() != null) {
            String gender = resume.getGender() == 1 ? "男" : (resume.getGender() == 2 ? "女" : "未知");
            sb.append("性别：").append(gender).append("\n");
        }
        if (resume.getAge() != null) sb.append("年龄：").append(resume.getAge()).append("\n");
        if (resume.getWorkYears() != null) sb.append("工作年限：").append(resume.getWorkYears()).append("年\n");
        if (resume.getEducationLevel() != null) sb.append("学历：").append(resume.getEducationLevel()).append("\n");
        sb.append("\n");
        
        // 求职意向
        sb.append("【求职意向】\n");
        if (resume.getExpectedPosition() != null) sb.append("期望职位：").append(resume.getExpectedPosition()).append("\n");
        if (resume.getExpectedCity() != null) sb.append("期望城市：").append(resume.getExpectedCity()).append("\n");
        if (resume.getExpectedSalaryMin() != null && resume.getExpectedSalaryMax() != null) {
            sb.append("期望薪资：").append(resume.getExpectedSalaryMin())
              .append("-").append(resume.getExpectedSalaryMax()).append("元\n");
        }
        sb.append("\n");
        
        // 自我介绍
        if (resume.getSelfIntroduction() != null && !resume.getSelfIntroduction().isEmpty()) {
            sb.append("【自我介绍】\n").append(resume.getSelfIntroduction()).append("\n\n");
        }
        
        // 教育经历
        if (resume.getEducations() != null && !resume.getEducations().isEmpty()) {
            sb.append("【教育经历】\n");
            for (ResumeEducation edu : resume.getEducations()) {
                sb.append("- ").append(edu.getSchool());
                if (edu.getMajor() != null) sb.append(" ").append(edu.getMajor());
                if (edu.getDegree() != null) sb.append(" ").append(edu.getDegree());
                if (edu.getStartDate() != null) sb.append(" ").append(edu.getStartDate());
                if (edu.getEndDate() != null) sb.append(" 至 ").append(edu.getEndDate());
                else sb.append(" 至今");
                if (edu.getGpa() != null) sb.append(" GPA:").append(edu.getGpa());
                sb.append("\n");
            }
            sb.append("\n");
        }
        
        // 工作经历
        if (resume.getWorkExperiences() != null && !resume.getWorkExperiences().isEmpty()) {
            sb.append("【工作经历】\n");
            for (ResumeWorkExperience work : resume.getWorkExperiences()) {
                sb.append("- ").append(work.getCompany());
                if (work.getPosition() != null) sb.append(" ").append(work.getPosition());
                if (work.getDepartment() != null) sb.append(" ").append(work.getDepartment());
                if (work.getStartDate() != null) sb.append(" ").append(work.getStartDate());
                if (work.getEndDate() != null) sb.append(" 至 ").append(work.getEndDate());
                else sb.append(" 至今");
                sb.append("\n");
                if (work.getDescription() != null && !work.getDescription().isEmpty()) {
                    sb.append("  工作内容：").append(work.getDescription()).append("\n");
                }
                if (work.getAchievements() != null && !work.getAchievements().isEmpty()) {
                    sb.append("  工作业绩：").append(work.getAchievements()).append("\n");
                }
            }
            sb.append("\n");
        }
        
        // 项目经历
        if (resume.getProjects() != null && !resume.getProjects().isEmpty()) {
            sb.append("【项目经历】\n");
            for (ResumeProject project : resume.getProjects()) {
                sb.append("- ").append(project.getProjectName());
                if (project.getRole() != null) sb.append(" - ").append(project.getRole());
                sb.append("\n");
                if (project.getTechStack() != null && !project.getTechStack().isEmpty()) {
                    sb.append("  技术栈：").append(project.getTechStack()).append("\n");
                }
                if (project.getDescription() != null && !project.getDescription().isEmpty()) {
                    sb.append("  项目描述：").append(project.getDescription()).append("\n");
                }
                if (project.getResponsibilities() != null && !project.getResponsibilities().isEmpty()) {
                    sb.append("  主要职责：").append(project.getResponsibilities()).append("\n");
                }
            }
            sb.append("\n");
        }
        
        // 技能清单
        if (resume.getSkills() != null && !resume.getSkills().isEmpty()) {
            sb.append("【技能清单】\n");
            for (ResumeSkill skill : resume.getSkills()) {
                sb.append("- ").append(skill.getSkillName());
                if (skill.getProficiency() != null) sb.append(" (熟练度:").append(skill.getProficiency()).append("%)");
                sb.append("\n");
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
}
