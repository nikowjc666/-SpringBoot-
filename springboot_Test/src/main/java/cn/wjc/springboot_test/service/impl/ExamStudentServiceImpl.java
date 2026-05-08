package cn.wjc.springboot_test.service.impl;

import cn.wjc.springboot_test.entity.ExamStudent;
import cn.wjc.springboot_test.mapper.ExamStudentMapper;
import cn.wjc.springboot_test.service.ExamStudentService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 考试学生关联表 服务实现类
 * </p>
 *
 * @author wjc
 * @since 2026-02-24
 */
@Service
public class ExamStudentServiceImpl extends ServiceImpl<ExamStudentMapper, ExamStudent> implements ExamStudentService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignStudentsToExam(Integer examId, List<Integer> studentIds, Integer teacherId) {
        if (examId == null || teacherId == null) {
            System.out.println("参数验证失败: examId=" + examId + ", teacherId=" + teacherId);
            return false;
        }

        // 允许 studentIds 为空或 null，表示清空所有学生
        final List<Integer> finalStudentIds;
        if (studentIds == null) {
            finalStudentIds = new ArrayList<>();
        } else {
            finalStudentIds = studentIds;
        }

        System.out.println("开始分配学生: examId=" + examId + ", studentIds=" + finalStudentIds + ", teacherId=" + teacherId);

        // 获取已分配的学生ID
        List<Integer> existingStudentIds = getAssignedStudentIds(examId);
        System.out.println("已分配的学生ID: " + existingStudentIds);

        // 需要新增的学生
        List<Integer> toAdd = finalStudentIds.stream()
                .filter(id -> !existingStudentIds.contains(id))
                .collect(Collectors.toList());
        System.out.println("需要新增的学生ID: " + toAdd);

        // 需要删除的学生
        List<Integer> toRemove = existingStudentIds.stream()
                .filter(id -> !finalStudentIds.contains(id))
                .collect(Collectors.toList());
        System.out.println("需要删除的学生ID: " + toRemove);

        // 批量新增
        if (!toAdd.isEmpty()) {
            List<ExamStudent> examStudents = new ArrayList<>();
            for (Integer studentId : toAdd) {
                ExamStudent examStudent = new ExamStudent();
                examStudent.setExamId(examId);
                examStudent.setStudentId(studentId);
                examStudent.setAssignedBy(teacherId);
                examStudent.setAssignedTime(LocalDateTime.now());
                examStudent.setIsAllowed(true);
                examStudent.setCreateTime(LocalDateTime.now());
                
                System.out.println("创建ExamStudent对象: examId=" + examId + ", studentId=" + studentId + ", assignedBy=" + teacherId);
                examStudents.add(examStudent);
            }
            System.out.println("准备批量插入 " + examStudents.size() + " 条记录");
            saveBatch(examStudents);
            System.out.println("批量插入成功");
        }

        // 批量删除
        if (!toRemove.isEmpty()) {
            System.out.println("准备删除 " + toRemove.size() + " 条记录");
            removeStudentsFromExam(examId, toRemove);
            System.out.println("批量删除成功");
        }

        System.out.println("分配学生完成");
        return true;
    }

    @Override
    public List<Integer> getAssignedStudentIds(Integer examId) {
        if (examId == null) {
            return new ArrayList<>();
        }

        LambdaQueryWrapper<ExamStudent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamStudent::getExamId, examId);
        wrapper.eq(ExamStudent::getIsAllowed, true);

        List<ExamStudent> examStudents = list(wrapper);
        return examStudents.stream()
                .map(ExamStudent::getStudentId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Integer> getAssignedExamIds(Integer studentId) {
        if (studentId == null) {
            System.out.println("学生ID为空，返回空列表");
            return new ArrayList<>();
        }

        System.out.println("查询学生ID=" + studentId + " 被分配的考试");

        LambdaQueryWrapper<ExamStudent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamStudent::getStudentId, studentId);
        wrapper.eq(ExamStudent::getIsAllowed, true);

        List<ExamStudent> examStudents = list(wrapper);
        System.out.println("查询到 " + examStudents.size() + " 条分配记录");

        List<Integer> examIds = examStudents.stream()
                .map(ExamStudent::getExamId)
                .collect(Collectors.toList());
        
        System.out.println("学生被分配的考试ID列表: " + examIds);
        return examIds;
    }

    @Override
    public boolean isStudentAssigned(Integer examId, Integer studentId) {
        if (examId == null || studentId == null) {
            return false;
        }

        LambdaQueryWrapper<ExamStudent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamStudent::getExamId, examId);
        wrapper.eq(ExamStudent::getStudentId, studentId);
        wrapper.eq(ExamStudent::getIsAllowed, true);

        return count(wrapper) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeStudentsFromExam(Integer examId, List<Integer> studentIds) {
        if (examId == null || studentIds == null || studentIds.isEmpty()) {
            return false;
        }

        LambdaQueryWrapper<ExamStudent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamStudent::getExamId, examId);
        wrapper.in(ExamStudent::getStudentId, studentIds);

        return remove(wrapper);
    }
}

