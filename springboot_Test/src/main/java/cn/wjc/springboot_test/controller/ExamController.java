package cn.wjc.springboot_test.controller;

import cn.wjc.springboot_test.common.QueryPageParam;
import cn.wjc.springboot_test.common.Result;
import cn.wjc.springboot_test.entity.Exam;
import cn.wjc.springboot_test.service.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author wjc
 * @since 2025-01-XX
 */
@RestController
@RequestMapping("/exam")
public class ExamController {

    @Autowired
    private ExamService examService;

    @Autowired
    private ExamStudentService examStudentService;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private ExamRecordService examRecordService;

    @Autowired
    private AnswerRecordService answerRecordService;

    @GetMapping("/list")
    public Result list(){
        List<Exam> list = examService.list();
        return Result.suc(list);
    }

    //新增
    @PostMapping("/save")
    public Result save(@RequestBody Exam exam){
        try {
            System.out.println("考试保存接口调用，考试数据: " + exam);
            // 数据验证
            if (exam.getTitle() == null || exam.getTitle().trim().isEmpty()) {
                return Result.result(400, "考试标题不能为空", 0L, null);
            }
            if (exam.getTotalScore() == null || exam.getTotalScore() <= 0) {
                return Result.result(400, "考试总分必须大于0", 0L, null);
            }
            if (exam.getPassScore() == null || exam.getPassScore() < 0) {
                return Result.result(400, "及格分数不能为负数", 0L, null);
            }
            if (exam.getPassScore() > exam.getTotalScore()) {
                return Result.result(400, "及格分数不能超过总分", 0L, null);
            }
            if (exam.getTimeLimit() == null || exam.getTimeLimit() <= 0) {
                return Result.result(400, "考试时长必须大于0分钟", 0L, null);
            }

        exam.setCreateTime(LocalDateTime.now());
        if(exam.getStatus() == null || exam.getStatus().isEmpty()){
            exam.setStatus("DRAFT");
        }

            boolean success = examService.save(exam);
            if (success) {
                return Result.suc(exam);
            } else {
                return Result.result(500, "保存考试失败", 0L, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "保存考试时发生错误：" + e.getMessage(), 0L, null);
        }
    }

    //更新
    @PostMapping("/update")
    public Result update(@RequestBody Exam exam){
        try {
            if (exam.getId() == null) {
                return Result.result(400, "考试ID不能为空", 0L, null);
            }

            // 数据验证（与保存时相同的验证逻辑）
            if (exam.getTitle() == null || exam.getTitle().trim().isEmpty()) {
                return Result.result(400, "考试标题不能为空", 0L, null);
            }
            if (exam.getTotalScore() == null || exam.getTotalScore() <= 0) {
                return Result.result(400, "考试总分必须大于0", 0L, null);
            }
            if (exam.getPassScore() == null || exam.getPassScore() < 0) {
                return Result.result(400, "及格分数不能为负数", 0L, null);
            }
            if (exam.getPassScore() > exam.getTotalScore()) {
                return Result.result(400, "及格分数不能超过总分", 0L, null);
            }
            if (exam.getTimeLimit() == null || exam.getTimeLimit() <= 0) {
                return Result.result(400, "考试时长必须大于0分钟", 0L, null);
            }

            boolean success = examService.updateById(exam);
            if (success) {
                return Result.suc(exam);
            } else {
                return Result.result(500, "更新考试失败，可能考试不存在", 0L, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "更新考试时发生错误：" + e.getMessage(), 0L, null);
        }
    }

    //删除（级联删除相关数据）
    @GetMapping("/del")
    @Transactional(rollbackFor = Exception.class)
    public Result del(Integer id){
        try {
            if (id == null) {
                return Result.result(400, "考试ID不能为空", 0L, null);
            }
            
            // 1. 检查考试是否存在
            Exam exam = examService.getById(id);
            if (exam == null) {
                return Result.result(404, "考试不存在", 0L, null);
            }
            
            // 2. 删除考试相关的答题记录（通过 exam_record_id）
            // 先获取该考试的所有考试记录ID
            LambdaQueryWrapper<cn.wjc.springboot_test.entity.ExamRecord> recordWrapper = new LambdaQueryWrapper<>();
            recordWrapper.eq(cn.wjc.springboot_test.entity.ExamRecord::getExamId, id);
            List<cn.wjc.springboot_test.entity.ExamRecord> examRecords = examRecordService.list(recordWrapper);
            
            if (!examRecords.isEmpty()) {
                List<Integer> recordIds = examRecords.stream()
                    .map(cn.wjc.springboot_test.entity.ExamRecord::getId)
                    .collect(java.util.stream.Collectors.toList());
                
                // 删除答题记录
                LambdaQueryWrapper<cn.wjc.springboot_test.entity.AnswerRecord> answerWrapper = new LambdaQueryWrapper<>();
                answerWrapper.in(cn.wjc.springboot_test.entity.AnswerRecord::getExamRecordId, recordIds);
                answerRecordService.remove(answerWrapper);
            }
            
            // 3. 删除考试记录
            examRecordService.remove(recordWrapper);
            
            // 4. 删除考试的题目
            LambdaQueryWrapper<cn.wjc.springboot_test.entity.Question> questionWrapper = new LambdaQueryWrapper<>();
            questionWrapper.eq(cn.wjc.springboot_test.entity.Question::getExamId, id);
            questionService.remove(questionWrapper);
            
            // 5. 删除考试学生关联（exam_student表有级联删除，但为了保险手动删除）
            LambdaQueryWrapper<cn.wjc.springboot_test.entity.ExamStudent> examStudentWrapper = new LambdaQueryWrapper<>();
            examStudentWrapper.eq(cn.wjc.springboot_test.entity.ExamStudent::getExamId, id);
            examStudentService.remove(examStudentWrapper);
            
            // 6. 最后删除考试本身
            boolean success = examService.removeById(id);
            
            if (success) {
                return Result.suc("删除成功");
            } else {
                return Result.result(500, "删除考试失败", 0L, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "删除考试时发生错误：" + e.getMessage(), 0L, null);
        }
    }

    //分页查询
    @PostMapping("/listpageC1")
    public Result listpageC1(@RequestBody QueryPageParam query){
        System.out.println("考试列表查询接口调用，请求参数: " + query);
        HashMap<String, Object> param = query.getParam();
        String title = (String)param.get("title");
        String status = (String)param.get("status");

        Page<Exam> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        LambdaQueryWrapper<Exam> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(title)){
            lambdaQueryWrapper.like(Exam::getTitle, title);
        }
        if (StringUtils.isNotBlank(status)){
            lambdaQueryWrapper.eq(Exam::getStatus, status);
        }
        lambdaQueryWrapper.orderByDesc(Exam::getCreateTime);

        IPage<Exam> result = examService.pageCC(page, lambdaQueryWrapper);
        System.out.println("查询结果: 总条数=" + result.getTotal() + ", 当前页数据条数=" + result.getRecords().size());

        return Result.suc(result.getRecords(), result.getTotal());
    }

    /**
     * 获取学生可参加的考试列表（只显示分配给该学生的考试）
     */
    @PostMapping("/getStudentAvailableExams")
    public Result getStudentAvailableExams(@RequestBody HashMap<String, Object> params){
        try {
            System.out.println("获取学生可参加的考试列表，参数: " + params);
            
            final Integer studentId = Integer.parseInt(params.get("studentId").toString());
            final Integer pageNum = params.get("pageNum") != null ? Integer.parseInt(params.get("pageNum").toString()) : 1;
            final Integer pageSize = params.get("pageSize") != null ? Integer.parseInt(params.get("pageSize").toString()) : 10;

            if (studentId == null) {
                return Result.result(400, "学生ID不能为空", 0L, null);
            }

            System.out.println("学生ID: " + studentId + ", 页码: " + pageNum + ", 每页大小: " + pageSize);

            // 1. 获取该学生被分配的考试ID列表
            List<Integer> examIds = examStudentService.getAssignedExamIds(studentId);
            System.out.println("学生被分配的考试ID列表: " + examIds);

            if (examIds.isEmpty()) {
                System.out.println("该学生没有被分配任何考试");
                return Result.suc(new java.util.ArrayList<>(), 0L);
            }

            // 2. 根据考试ID列表查询考试详情
            LambdaQueryWrapper<Exam> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(Exam::getId, examIds);
            wrapper.eq(Exam::getStatus, "PUBLISHED"); // 只显示已发布的考试
            wrapper.orderByDesc(Exam::getCreateTime);

            Page<Exam> page = new Page<>(pageNum, pageSize);
            IPage<Exam> result = examService.pageCC(page, wrapper);

            System.out.println("查询到 " + result.getTotal() + " 个考试，当前页 " + result.getRecords().size() + " 条");

            return Result.suc(result.getRecords(), result.getTotal());
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("获取考试列表失败: " + e.getMessage());
            return Result.result(500, "获取考试列表失败：" + e.getMessage(), 0L, null);
        }
    }

    /**
     * 获取考试详情（供学生查看）
     */
    @GetMapping("/getExamDetail")
    public Result getExamDetail(@RequestParam Integer examId, @RequestParam Integer studentId){
        try {
            if (examId == null || studentId == null) {
                return Result.result(400, "参数不完整", 0L, null);
            }

            // 检查学生是否被分配到该考试
            boolean isAssigned = examStudentService.isStudentAssigned(examId, studentId);
            if (!isAssigned) {
                return Result.result(403, "您没有权限查看该考试", 0L, null);
            }

            // 获取考试详情
            Exam exam = examService.getById(examId);
            if (exam == null) {
                return Result.result(404, "考试不存在", 0L, null);
            }

            return Result.suc(exam);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "获取考试详情失败：" + e.getMessage(), 0L, null);
        }
    }
}
