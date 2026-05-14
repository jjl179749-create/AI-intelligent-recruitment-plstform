package org.example.recsystem.module.user.service;

import org.example.recsystem.common.exception.BusinessException;
import org.example.recsystem.module.user.dto.request.AddEducationRequest;
import org.example.recsystem.module.user.dto.request.AddWorkExperienceRequest;
import org.example.recsystem.module.user.dto.request.UpdateJobSeekerProfileRequest;
import org.example.recsystem.module.user.entity.Education;
import org.example.recsystem.module.user.entity.JobSeekerProfile;
import org.example.recsystem.module.user.entity.WorkExperience;
import org.example.recsystem.module.user.mapper.EducationMapper;
import org.example.recsystem.module.user.mapper.JobSeekerProfileMapper;
import org.example.recsystem.module.user.mapper.WorkExperienceMapper;
import org.example.recsystem.module.user.service.impl.ProfileServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ProfileService单元测试
 */
@DisplayName("ProfileService单元测试")
class ProfileServiceTest {

    @Mock
    private JobSeekerProfileMapper jobSeekerProfileMapper;

    @Mock
    private EducationMapper educationMapper;

    @Mock
    private WorkExperienceMapper workExperienceMapper;

    @Mock
    private StringRedisTemplate redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private ProfileServiceImpl profileService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    @DisplayName("测试获取求职者档案-缓存命中")
    void testGetJobSeekerProfile_CacheHit() {
        // 准备测试数据
        Long userId = 1L;
        String cacheKey = "user:profile:seeker:" + userId;
        String cachedJson = "{\"id\":1,\"userId\":1,\"realName\":\"张三\"}";

        // 模拟Redis缓存命中
        when(valueOperations.get(cacheKey)).thenReturn(cachedJson);

        // 执行测试
        JobSeekerProfile profile = profileService.getJobSeekerProfile(userId);

        // 验证结果（简化处理）
        verify(valueOperations, times(1)).get(cacheKey);
        verify(jobSeekerProfileMapper, never()).selectByUserId(userId);
    }

    @Test
    @DisplayName("测试获取求职者档案-数据库查询")
    void testGetJobSeekerProfile_FromDatabase() {
        // 准备测试数据
        Long userId = 1L;
        String cacheKey = "user:profile:seeker:" + userId;

        JobSeekerProfile profile = new JobSeekerProfile();
        profile.setId(1L);
        profile.setUserId(userId);
        profile.setRealName("张三");

        // 模拟缓存未命中，数据库查询成功
        when(valueOperations.get(cacheKey)).thenReturn(null);
        when(jobSeekerProfileMapper.selectByUserId(userId)).thenReturn(profile);

        // 执行测试
        JobSeekerProfile result = profileService.getJobSeekerProfile(userId);

        // 验证结果
        assertNotNull(result);
        assertEquals("张三", result.getRealName());
        verify(jobSeekerProfileMapper, times(1)).selectByUserId(userId);
        verify(valueOperations, times(1)).set(eq(cacheKey), anyString(), anyLong(), any());
    }

    @Test
    @DisplayName("测试更新求职者档案")
    void testUpdateJobSeekerProfile() {
        // 准备测试数据
        Long userId = 1L;
        UpdateJobSeekerProfileRequest request = new UpdateJobSeekerProfileRequest();
        request.setRealName("李四");
        request.setExpectedSalaryMin(new BigDecimal("8000"));
        request.setExpectedSalaryMax(new BigDecimal("12000"));

        JobSeekerProfile existingProfile = new JobSeekerProfile();
        existingProfile.setId(1L);
        existingProfile.setUserId(userId);
        existingProfile.setRealName("张三");

        // 模拟查询到现有档案
        when(jobSeekerProfileMapper.selectByUserId(userId)).thenReturn(existingProfile);
        when(jobSeekerProfileMapper.updateByUserId(any(JobSeekerProfile.class))).thenReturn(1);

        // 执行测试
        profileService.updateJobSeekerProfile(userId, request);

        // 验证更新操作
        verify(jobSeekerProfileMapper, times(1)).updateByUserId(any(JobSeekerProfile.class));
        // 验证缓存删除
        verify(valueOperations, times(1)).getAndDelete("user:profile:seeker:" + userId);
    }

    @Test
    @DisplayName("测试获取教育经历列表")
    void testGetEducations() {
        // 准备测试数据
        Long userId = 1L;
        
        Education edu1 = new Education();
        edu1.setId(1L);
        edu1.setSchool("清华大学");
        
        Education edu2 = new Education();
        edu2.setId(2L);
        edu2.setSchool("北京大学");
        
        List<Education> expectedList = Arrays.asList(edu1, edu2);

        // 模拟数据库查询
        when(educationMapper.selectByUserIdOrderBySort(userId)).thenReturn(expectedList);

        // 执行测试
        List<Education> result = profileService.getEducations(userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("清华大学", result.get(0).getSchool());
        verify(educationMapper, times(1)).selectByUserIdOrderBySort(userId);
    }

    @Test
    @DisplayName("测试添加教育经历")
    void testAddEducation() {
        // 准备测试数据
        Long userId = 1L;
        AddEducationRequest request = new AddEducationRequest();
        request.setSchool("复旦大学");
        request.setMajor("计算机科学");
        request.setDegree("本科");
        request.setStartDate(LocalDate.of(2018, 9, 1));
        request.setEndDate(LocalDate.of(2022, 6, 30));

        // 模拟插入成功
        when(educationMapper.insert(any(Education.class))).thenReturn(1);

        // 执行测试
        Long educationId = profileService.addEducation(userId, request);

        // 验证结果
        assertNotNull(educationId);
        verify(educationMapper, times(1)).insert(any(Education.class));
    }

    @Test
    @DisplayName("测试更新教育经历")
    void testUpdateEducation() {
        // 准备测试数据
        Long educationId = 1L;
        AddEducationRequest request = new AddEducationRequest();
        request.setSchool("上海交通大学");
        request.setMajor("软件工程");

        Education existingEducation = new Education();
        existingEducation.setId(educationId);
        existingEducation.setUserId(1L);
        existingEducation.setSchool("复旦大学");

        // 模拟查询到现有记录
        when(educationMapper.selectById(educationId)).thenReturn(existingEducation);
        when(educationMapper.updateById(any(Education.class))).thenReturn(1);

        // 执行测试
        profileService.updateEducation(educationId, request);

        // 验证更新操作
        verify(educationMapper, times(1)).updateById(any(Education.class));
    }

    @Test
    @DisplayName("测试删除教育经历")
    void testDeleteEducation() {
        // 准备测试数据
        Long educationId = 1L;

        Education education = new Education();
        education.setId(educationId);
        education.setUserId(1L);

        // 模拟查询到记录
        when(educationMapper.selectById(educationId)).thenReturn(education);
        when(educationMapper.deleteById(educationId)).thenReturn(1);

        // 执行测试
        profileService.deleteEducation(educationId);

        // 验证删除操作
        verify(educationMapper, times(1)).deleteById(educationId);
    }

    @Test
    @DisplayName("测试删除不存在的教育经历")
    void testDeleteEducation_NotFound() {
        // 准备测试数据
        Long educationId = 999L;

        // 模拟查询不到记录
        when(educationMapper.selectById(educationId)).thenReturn(null);

        // 执行测试并验证异常
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            profileService.deleteEducation(educationId);
        });

        assertEquals("教育经历不存在", exception.getMessage());
        verify(educationMapper, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("测试获取工作经历列表")
    void testGetWorkExperiences() {
        // 准备测试数据
        Long userId = 1L;
        
        WorkExperience exp1 = new WorkExperience();
        exp1.setId(1L);
        exp1.setCompany("阿里巴巴");
        
        WorkExperience exp2 = new WorkExperience();
        exp2.setId(2L);
        exp2.setCompany("腾讯");
        
        List<WorkExperience> expectedList = Arrays.asList(exp1, exp2);

        // 模拟数据库查询
        when(workExperienceMapper.selectByUserIdOrderBySort(userId)).thenReturn(expectedList);

        // 执行测试
        List<WorkExperience> result = profileService.getWorkExperiences(userId);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("阿里巴巴", result.get(0).getCompany());
        verify(workExperienceMapper, times(1)).selectByUserIdOrderBySort(userId);
    }

    @Test
    @DisplayName("测试添加工作经历")
    void testAddWorkExperience() {
        // 准备测试数据
        Long userId = 1L;
        AddWorkExperienceRequest request = new AddWorkExperienceRequest();
        request.setCompany("字节跳动");
        request.setPosition("Java开发工程师");
        request.setStartDate(LocalDate.of(2022, 7, 1));

        // 模拟插入成功
        when(workExperienceMapper.insert(any(WorkExperience.class))).thenReturn(1);

        // 执行测试
        Long experienceId = profileService.addWorkExperience(userId, request);

        // 验证结果
        assertNotNull(experienceId);
        verify(workExperienceMapper, times(1)).insert(any(WorkExperience.class));
    }

    @Test
    @DisplayName("测试更新工作经历")
    void testUpdateWorkExperience() {
        // 准备测试数据
        Long experienceId = 1L;
        AddWorkExperienceRequest request = new AddWorkExperienceRequest();
        request.setCompany("美团");
        request.setPosition("高级开发工程师");

        WorkExperience existingExp = new WorkExperience();
        existingExp.setId(experienceId);
        existingExp.setUserId(1L);
        existingExp.setCompany("字节跳动");

        // 模拟查询到现有记录
        when(workExperienceMapper.selectById(experienceId)).thenReturn(existingExp);
        when(workExperienceMapper.updateById(any(WorkExperience.class))).thenReturn(1);

        // 执行测试
        profileService.updateWorkExperience(experienceId, request);

        // 验证更新操作
        verify(workExperienceMapper, times(1)).updateById(any(WorkExperience.class));
    }

    @Test
    @DisplayName("测试删除工作经历")
    void testDeleteWorkExperience() {
        // 准备测试数据
        Long experienceId = 1L;

        WorkExperience experience = new WorkExperience();
        experience.setId(experienceId);
        experience.setUserId(1L);

        // 模拟查询到记录
        when(workExperienceMapper.selectById(experienceId)).thenReturn(experience);
        when(workExperienceMapper.deleteById(experienceId)).thenReturn(1);

        // 执行测试
        profileService.deleteWorkExperience(experienceId);

        // 验证删除操作
        verify(workExperienceMapper, times(1)).deleteById(experienceId);
    }
}
