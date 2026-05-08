package cn.wjc.springboot_test.controller;

import cn.wjc.springboot_test.common.QueryPageParam;
import cn.wjc.springboot_test.common.Result;
import cn.wjc.springboot_test.entity.AnswerRecord;
import cn.wjc.springboot_test.entity.Exam;
import cn.wjc.springboot_test.entity.ExamRecord;
import cn.wjc.springboot_test.entity.Question;
import cn.wjc.springboot_test.entity.User;
import cn.wjc.springboot_test.service.AnswerRecordService;
import cn.wjc.springboot_test.service.ExamRecordService;
import cn.wjc.springboot_test.service.ExamService;
import cn.wjc.springboot_test.service.QuestionService;
import cn.wjc.springboot_test.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author wjc
 * @since 2025-01-XX
 */
@RestController
@RequestMapping("/examRecord")
public class ExamRecordController {

    @Autowired
    private ExamRecordService examRecordService;
    
    @Autowired
    private AnswerRecordService answerRecordService;
    
    @Autowired
    private ExamService examService;
    
    @Autowired
    private QuestionService questionService;
    
    @Autowired
    private UserService userService;

    /**
     * 开始考试 - 创建考试记录
     */
    @PostMapping("/start")
    public Result startExam(@RequestBody Map<String, Object> data) {
        try {
            Integer userId = (Integer) data.get("userId");
            Integer examId = (Integer) data.get("examId");
            
            if (userId == null || examId == null) {
                return Result.fail();
            }
            
            // 检查考试是否存在
            Exam exam = examService.getById(examId);
            if (exam == null) {
                return Result.result(404, "考试不存在", 0L, null);
            }
            
            // 检查考试状态
            if (!"PUBLISHED".equals(exam.getStatus())) {
                return Result.result(400, "考试未发布或已结束，无法参加", 0L, null);
            }
            
            // 检查考试时间
            LocalDateTime now = LocalDateTime.now();
            if (exam.getStartTime() != null && now.isBefore(exam.getStartTime())) {
                return Result.result(400, "考试尚未开始", 0L, null);
            }
            if (exam.getEndTime() != null && now.isAfter(exam.getEndTime())) {
                // 考试已结束，自动更新状态
                exam.setStatus("ENDED");
                examService.updateById(exam);
                return Result.result(400, "考试已结束，无法参加", 0L, null);
            }
            
            // 检查是否已经提交过考试（只能参加一次）
            LambdaQueryWrapper<ExamRecord> submittedWrapper = new LambdaQueryWrapper<>();
            submittedWrapper.eq(ExamRecord::getUserId, userId);
            submittedWrapper.eq(ExamRecord::getExamId, examId);
            submittedWrapper.eq(ExamRecord::getStatus, "SUBMITTED");
            ExamRecord submittedRecord = examRecordService.getOne(submittedWrapper);
            
            if (submittedRecord != null) {
                return Result.result(400, "您已经参加过该考试，不能重复参加", 0L, null);
            }
            
            // 检查是否已经有进行中的考试记录
            LambdaQueryWrapper<ExamRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ExamRecord::getUserId, userId);
            wrapper.eq(ExamRecord::getExamId, examId);
            wrapper.eq(ExamRecord::getStatus, "IN_PROGRESS");
            ExamRecord existingRecord = examRecordService.getOne(wrapper);
            
            if (existingRecord != null) {
                // 检查进行中的考试是否已超时
                if (exam.getEndTime() != null && now.isAfter(exam.getEndTime())) {
                    return Result.result(400, "考试已结束", 0L, null);
                }
                return Result.suc(existingRecord);
            }
            
            // 创建新的考试记录
            ExamRecord record = new ExamRecord();
            record.setUserId(userId);
            record.setExamId(examId);
            record.setStartTime(LocalDateTime.now());
            record.setStatus("IN_PROGRESS");
            record.setTotalScore(BigDecimal.ZERO);
            
            examRecordService.save(record);
            return Result.suc(record);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail();
        }
    }

    /**
     * 提交考试 - 保存成绩
     * @param submitData 提交数据，包含：
     *                   - recordId: 考试记录ID
     *                   - answers: 答案列表 [{questionId: 1, userAnswer: "A"}, ...]
     */
    @PostMapping("/submit")
    @SuppressWarnings("unchecked")
    public Result submitExam(@RequestBody Map<String, Object> submitData) {
        try {
            Integer recordId = Integer.parseInt(submitData.get("recordId").toString());
            List<Map<String, Object>> answers = (List<Map<String, Object>>) submitData.get("answers");
            Integer cheatingCount = submitData.get("cheatingCount") != null
                    ? Integer.parseInt(submitData.get("cheatingCount").toString()) : 0;
            String cheatingRecords = submitData.get("cheatingRecords") != null
                    ? submitData.get("cheatingRecords").toString() : null;
            
            // 获取考试记录
            ExamRecord record = examRecordService.getById(recordId);
            if (record == null || !"IN_PROGRESS".equals(record.getStatus())) {
                return Result.fail();
            }
            
            // 获取考试信息
            Exam exam = examService.getById(record.getExamId());
            if (exam == null) {
                return Result.fail();
            }
            
            // 检查考试是否已结束
            LocalDateTime now = LocalDateTime.now();
            if (exam.getEndTime() != null && now.isAfter(exam.getEndTime())) {
                // 考试已结束，自动更新考试状态
                exam.setStatus("ENDED");
                examService.updateById(exam);
            }
            
            // 获取所有题目
            LambdaQueryWrapper<Question> questionWrapper = new LambdaQueryWrapper<>();
            questionWrapper.eq(Question::getExamId, record.getExamId());
            questionWrapper.orderByAsc(Question::getOrderNum);
            List<Question> questions = questionService.list(questionWrapper);
            
            // 计算总分
            BigDecimal totalScore = BigDecimal.ZERO;
            
            // 保存答案并计算得分
            for (Question question : questions) {
                // 查找学生的答案
                String userAnswer = "";
                for (Map<String, Object> answer : answers) {
                    Integer questionId = Integer.parseInt(answer.get("questionId").toString());
                    if (question.getId().equals(questionId)) {
                        userAnswer = answer.get("userAnswer") != null ? answer.get("userAnswer").toString() : "";
                        break;
                    }
                }
                
                // 判断是否正确并计算得分
                BigDecimal questionScore = checkAnswerAndGetScore(question, userAnswer);
                
                // 累加实际得分
                totalScore = totalScore.add(questionScore);
                
                // 保存或更新答题记录
                LambdaQueryWrapper<AnswerRecord> answerWrapper = new LambdaQueryWrapper<>();
                answerWrapper.eq(AnswerRecord::getExamRecordId, recordId);
                answerWrapper.eq(AnswerRecord::getQuestionId, question.getId());
                AnswerRecord answerRecord = answerRecordService.getOne(answerWrapper);
                
                if (answerRecord == null) {
                    answerRecord = new AnswerRecord();
                    answerRecord.setExamRecordId(recordId);
                    answerRecord.setQuestionId(question.getId());
                    answerRecord.setCreateTime(LocalDateTime.now());
                }
                
                answerRecord.setUserAnswer(userAnswer);
                answerRecord.setScore(questionScore);
                
                if (answerRecord.getId() == null) {
                    answerRecordService.save(answerRecord);
                } else {
                    answerRecordService.updateById(answerRecord);
                }
            }
            
            // 更新考试记录
            record.setEndTime(LocalDateTime.now());
            record.setTotalScore(totalScore);
            record.setStatus("SUBMITTED");
            record.setCheatingCount(cheatingCount);
            record.setCheatingRecords(cheatingRecords);
            
            examRecordService.updateById(record);
            
            return Result.suc(record);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail();
        }
    }
    
    /**
     * 判断答案是否正确并返回得分
     */
    private BigDecimal checkAnswerAndGetScore(Question question, String userAnswer) {

        if (userAnswer == null || userAnswer.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        String correctAnswer = question.getAnswer();
        if (correctAnswer == null || correctAnswer.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        String type = question.getType();
        userAnswer = userAnswer.trim();
        correctAnswer = correctAnswer.trim();

        // 单选题、判断题、填空题：直接比较（忽略大小写）
        if ("SINGLE_CHOICE".equals(type) || "TRUE_FALSE".equals(type) || "FILL_BLANK".equals(type)) {
            boolean isCorrect = correctAnswer.equalsIgnoreCase(userAnswer);
            if (isCorrect) {

                return question.getScore();
            }
            return BigDecimal.ZERO;
        }
        
        // 多选题：比较答案集合（顺序无关，忽略大小写）
        if ("MULTIPLE_CHOICE".equals(type)) {
            String[] correctArray = correctAnswer.toUpperCase().split(",");
            String[] userArray = userAnswer.toUpperCase().split(",");

            if (correctArray.length != userArray.length) {
                return BigDecimal.ZERO;
            }
            
            // 排序后比较
            java.util.Arrays.sort(correctArray);
            java.util.Arrays.sort(userArray);

            boolean isCorrect = java.util.Arrays.equals(correctArray, userArray);

            if (isCorrect) {

                return question.getScore();
            }

            return BigDecimal.ZERO;
        }
        
        // 简答题：需要人工评分，这里默认返回0分
        if ("SHORT_ANSWER".equals(type)) {

            return BigDecimal.ZERO; // 简答题需要人工评分
        }

        return BigDecimal.ZERO;
    }

    /**
     * 获取考试记录列表
     */
    @GetMapping("/list")
    public Result list() {
        List<ExamRecord> list = examRecordService.list();
        return Result.suc(list);
    }

    /**
     * 根据用户ID获取考试记录
     */
    @GetMapping("/listByUserId")
    public Result listByUserId(Integer userId) {
        LambdaQueryWrapper<ExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamRecord::getUserId, userId);
        wrapper.orderByDesc(ExamRecord::getCreateTime);
        List<ExamRecord> list = examRecordService.list(wrapper);
        return Result.suc(list);
    }

    /**
     * 根据考试ID获取考试记录
     */
    @GetMapping("/listByExamId")
    public Result listByExamId(Integer examId) {
        LambdaQueryWrapper<ExamRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamRecord::getExamId, examId);
        wrapper.orderByDesc(ExamRecord::getCreateTime);
        List<ExamRecord> list = examRecordService.list(wrapper);
        return Result.suc(list);
    }

    /**
     * 获取考试记录详情（包含答题详情和题目信息）
     */
    @GetMapping("/detail")
    public Result getDetail(Integer recordId) {
        ExamRecord record = examRecordService.getById(recordId);
        if (record == null) {
            return Result.fail();
        }

        // 获取答题详情
        LambdaQueryWrapper<AnswerRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnswerRecord::getExamRecordId, recordId);
        List<AnswerRecord> answers = answerRecordService.list(wrapper);

        // 为每个答题记录关联题目信息
        List<Map<String, Object>> detailedAnswers = new ArrayList<>();
        for (AnswerRecord answer : answers) {
            Map<String, Object> answerDetail = new HashMap<>();
            answerDetail.put("id", answer.getId());
            answerDetail.put("examRecordId", answer.getExamRecordId());
            answerDetail.put("questionId", answer.getQuestionId());
            answerDetail.put("userAnswer", answer.getUserAnswer());
            answerDetail.put("score", answer.getScore());
            answerDetail.put("createTime", answer.getCreateTime());

            // 获取题目信息
            Question question = questionService.getById(answer.getQuestionId());
            if (question != null) {
                answerDetail.put("questionContent", question.getContent());
                answerDetail.put("questionType", question.getType());
                answerDetail.put("questionScore", question.getScore());
                answerDetail.put("orderNum", question.getOrderNum());
                answerDetail.put("correctAnswer", question.getAnswer());
            }

            detailedAnswers.add(answerDetail);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("record", record);
        result.put("cheatingCount", record.getCheatingCount());
        result.put("cheatingRecords", record.getCheatingRecords());
        result.put("answers", detailedAnswers);

        return Result.suc(result);
    }

    /**
     * 分页查询（包含学生姓名）
     */
    @PostMapping("/listpageC1")
    public Result listpageC1(@RequestBody QueryPageParam query) {
        HashMap<String, Object> param = query.getParam();
        Object userIdObj = param.get("userId");
        Object examIdObj = param.get("examId");
        String status = (String) param.get("status");

        Page<ExamRecord> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        LambdaQueryWrapper<ExamRecord> lambdaQueryWrapper = new LambdaQueryWrapper<>();

        if (userIdObj != null && !userIdObj.toString().isEmpty()) {
            try {
                lambdaQueryWrapper.eq(ExamRecord::getUserId, Integer.parseInt(userIdObj.toString()));
            } catch (NumberFormatException e) {
                // 忽略解析错误
            }
        }
        if (examIdObj != null && !examIdObj.toString().isEmpty()) {
            try {
                lambdaQueryWrapper.eq(ExamRecord::getExamId, Integer.parseInt(examIdObj.toString()));
            } catch (NumberFormatException e) {
                // 忽略解析错误
            }
        }
        if (status != null && !status.isEmpty()) {
            lambdaQueryWrapper.eq(ExamRecord::getStatus, status);
        }
        lambdaQueryWrapper.orderByDesc(ExamRecord::getCreateTime);

        IPage<ExamRecord> result = examRecordService.pageCC(page, lambdaQueryWrapper);
        System.out.println("total==" + result.getTotal());

        // 为每条记录添加学生信息和考试名称
        List<Map<String, Object>> recordsWithUserName = new ArrayList<>();
        for (ExamRecord record : result.getRecords()) {
            Map<String, Object> recordData = new HashMap<>();
            recordData.put("id", record.getId());
            recordData.put("userId", record.getUserId());
            recordData.put("examId", record.getExamId());
            recordData.put("startTime", record.getStartTime());
            recordData.put("endTime", record.getEndTime());
            recordData.put("totalScore", record.getTotalScore());
            recordData.put("status", record.getStatus());
            recordData.put("cheatingCount", record.getCheatingCount());
            recordData.put("cheatingRecords", record.getCheatingRecords());
            recordData.put("createTime", record.getCreateTime());
            
            // 获取学生信息（学号和姓名）
            User user = userService.getById(record.getUserId());
            if (user != null) {
                recordData.put("userNo", user.getNo());
                recordData.put("userName", user.getName());
            } else {
                recordData.put("userNo", "未知");
                recordData.put("userName", "未知");
            }
            
            // 获取考试名称
            Exam exam = examService.getById(record.getExamId());
            if (exam != null) {
                recordData.put("examTitle", exam.getTitle());
            } else {
                recordData.put("examTitle", "未知");
            }
            
            recordsWithUserName.add(recordData);
        }

        return Result.suc(recordsWithUserName, result.getTotal());
    }

    /**
     * 更新试卷评分（教师评分）
     */
    @PostMapping("/updateScore")
    public Result updateScore(@RequestBody Map<String, Object> updateData) {
        try {
            Integer recordId = Integer.parseInt(updateData.get("recordId").toString());
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> answers = (List<Map<String, Object>>) updateData.get("answers");
            
            // 获取考试记录
            ExamRecord record = examRecordService.getById(recordId);
            if (record == null) {
                return Result.fail();
            }
            
            // 更新每道题的分数
            BigDecimal totalScore = BigDecimal.ZERO;
            for (Map<String, Object> answerData : answers) {
                Integer answerId = Integer.parseInt(answerData.get("id").toString());
                BigDecimal score = new BigDecimal(answerData.get("score").toString());
                
                // 更新答题记录的分数
                AnswerRecord answerRecord = answerRecordService.getById(answerId);
                if (answerRecord != null) {
                    answerRecord.setScore(score);
                    answerRecordService.updateById(answerRecord);
                    
                    // 累加总分
                    totalScore = totalScore.add(score);
                }
            }
            
            // 更新考试记录的总分
            record.setTotalScore(totalScore);
            examRecordService.updateById(record);
            
            return Result.suc(record);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.fail();
        }
    }

    /**
     * 删除考试记录（级联删除答题记录）
     */
    @GetMapping("/del")
    public Result del(Integer id) {
        try {
            // 先删除该考试记录下的所有答题记录
            LambdaQueryWrapper<AnswerRecord> answerWrapper = new LambdaQueryWrapper<>();
            answerWrapper.eq(AnswerRecord::getExamRecordId, id);
            answerRecordService.remove(answerWrapper);
            
            // 再删除考试记录
            boolean success = examRecordService.removeById(id);
            
            return success ? Result.suc() : Result.fail();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("删除考试记录失败：" + e.getMessage());
            return Result.fail();
        }
    }

    /**
     * 获取学生的考试记录（分页，包含考试详细信息）
     */
    @PostMapping("/getStudentExamRecords")
    public Result getStudentExamRecords(@RequestBody Map<String, Object> params) {
        try {
            Integer userId = Integer.parseInt(params.get("userId").toString());
            Integer pageNum = Integer.parseInt(params.get("pageNum").toString());
            Integer pageSize = Integer.parseInt(params.get("pageSize").toString());

            // 分页查询考试记录
            Page<ExamRecord> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<ExamRecord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ExamRecord::getUserId, userId);
            wrapper.orderByDesc(ExamRecord::getCreateTime);

            IPage<ExamRecord> result = examRecordService.pageCC(page, wrapper);

            // 为每个考试记录添加考试详细信息
            List<Map<String, Object>> recordsWithExam = new ArrayList<>();
            for (ExamRecord record : result.getRecords()) {
                Map<String, Object> recordData = new HashMap<>();
                recordData.put("id", record.getId());
                recordData.put("examId", record.getExamId());
                recordData.put("userId", record.getUserId());
                recordData.put("startTime", record.getStartTime());
                recordData.put("endTime", record.getEndTime());
                recordData.put("totalScore", record.getTotalScore());
                recordData.put("status", record.getStatus());
                recordData.put("createTime", record.getCreateTime());

                // 获取考试信息
                Exam exam = examService.getById(record.getExamId());
                if (exam != null) {
                    recordData.put("examTitle", exam.getTitle());
                    recordData.put("description", exam.getDescription());
                    recordData.put("passScore", exam.getPassScore());
                    recordData.put("timeLimit", exam.getTimeLimit());
                    recordData.put("examTotalScore", exam.getTotalScore());
                }

                recordsWithExam.add(recordData);
            }

            return Result.suc(recordsWithExam, result.getTotal());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "获取考试记录失败：" + e.getMessage(), 0L, null);
        }
    }
}

