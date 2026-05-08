package cn.wjc.springboot_test.service;

import cn.wjc.springboot_test.entity.ExamStudent;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 考试学生关联表 服务类
 * </p>
 *
 * @author wjc
 * @since 2026-02-24
 */
public interface ExamStudentService extends IService<ExamStudent> {

    /**
     * 为考试分配学生
     * @param examId 考试ID
     * @param studentIds 学生ID列表
     * @param teacherId 老师ID
     * @return 是否成功
     */
    boolean assignStudentsToExam(Integer examId, List<Integer> studentIds, Integer teacherId);

    /**
     * 获取考试已分配的学生ID列表
     * @param examId 考试ID
     * @return 学生ID列表
     */
    List<Integer> getAssignedStudentIds(Integer examId);

    /**
     * 获取学生被分配的考试ID列表
     * @param studentId 学生ID
     * @return 考试ID列表
     */
    List<Integer> getAssignedExamIds(Integer studentId);

    /**
     * 检查学生是否被分配到该考试
     * @param examId 考试ID
     * @param studentId 学生ID
     * @return 是否被分配
     */
    boolean isStudentAssigned(Integer examId, Integer studentId);

    /**
     * 移除考试的学生分配
     * @param examId 考试ID
     * @param studentIds 学生ID列表
     * @return 是否成功
     */
    boolean removeStudentsFromExam(Integer examId, List<Integer> studentIds);
}

