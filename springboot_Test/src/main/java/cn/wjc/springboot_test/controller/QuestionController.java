package cn.wjc.springboot_test.controller;

import cn.wjc.springboot_test.common.QueryPageParam;
import cn.wjc.springboot_test.common.Result;
import cn.wjc.springboot_test.entity.Question;
import cn.wjc.springboot_test.service.QuestionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
@RequestMapping("/question")
public class QuestionController {

    @Autowired
    private QuestionService questionService;

    @GetMapping("/list")
    public List<Question> list(){
        return questionService.list();
    }

    //根据考试ID获取题目列表
    @GetMapping("/listByExamId")
    public Result listByExamId(Integer examId){
        LambdaQueryWrapper<Question> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Question::getExamId, examId);
        wrapper.orderByAsc(Question::getOrderNum);
        List<Question> list = questionService.list(wrapper);

        List<Question> sortedList = new ArrayList<>(list);
        sortedList.sort((q1, q2) -> {
            int typeDiff = Integer.compare(getTypeOrder(q1.getType()), getTypeOrder(q2.getType()));
            if (typeDiff != 0) {
                return typeDiff;
            }

            int orderNum1 = q1.getOrderNum() != null ? q1.getOrderNum() : Integer.MAX_VALUE;
            int orderNum2 = q2.getOrderNum() != null ? q2.getOrderNum() : Integer.MAX_VALUE;
            if (orderNum1 != orderNum2) {
                return Integer.compare(orderNum1, orderNum2);
            }

            int id1 = q1.getId() != null ? q1.getId() : 0;
            int id2 = q2.getId() != null ? q2.getId() : 0;
            return Integer.compare(id1, id2);
        });

        return Result.suc(sortedList);
    }

    private int getTypeOrder(String type) {
        if ("SINGLE_CHOICE".equals(type)) {
            return 1;
        }
        if ("MULTIPLE_CHOICE".equals(type)) {
            return 2;
        }
        if ("FILL_BLANK".equals(type)) {
            return 3;
        }
        if ("TRUE_FALSE".equals(type)) {
            return 4;
        }
        if ("SHORT_ANSWER".equals(type)) {
            return 5;
        }
        return 99;
    }

    //获取题库题目列表（分页）
    @PostMapping("/listQuestionBank")
    public Result listQuestionBank(@RequestBody QueryPageParam query){
        HashMap<String, Object> param = query.getParam();
        String type = (String)param.get("type");
        String content = (String)param.get("content");

        Page<Question> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        LambdaQueryWrapper<Question> lambdaQueryWrapper = new LambdaQueryWrapper<>();

        // 只查询题库题目（exam_id为null）
        lambdaQueryWrapper.isNull(Question::getExamId);

        if (StringUtils.isNotBlank(type)){
            lambdaQueryWrapper.eq(Question::getType, type);
        }
        if (StringUtils.isNotBlank(content)){
            lambdaQueryWrapper.like(Question::getContent, content);
        }
        lambdaQueryWrapper.last("ORDER BY CASE type " +
                "WHEN 'SINGLE_CHOICE' THEN 1 " +
                "WHEN 'MULTIPLE_CHOICE' THEN 2 " +
                "WHEN 'FILL_BLANK' THEN 3 " +
                "WHEN 'TRUE_FALSE' THEN 4 " +
                "WHEN 'SHORT_ANSWER' THEN 5 " +
                "ELSE 99 END, create_time DESC");

        IPage<Question> result = questionService.pageCC(page, lambdaQueryWrapper);
        return Result.suc(result.getRecords(), result.getTotal());
    }

    //添加到题库
    @PostMapping("/saveToBank")
    public Result saveToBank(@RequestBody Question question){
        try {
            // 数据验证
            if (question.getContent() == null || question.getContent().trim().isEmpty()) {
                return Result.result(400, "题目内容不能为空", 0L, null);
            }
            if (question.getType() == null || question.getType().trim().isEmpty()) {
                return Result.result(400, "题目类型不能为空", 0L, null);
            }
            if (question.getAnswer() == null || question.getAnswer().trim().isEmpty()) {
                return Result.result(400, "参考答案不能为空", 0L, null);
            }
            if (question.getScore() == null) {
                return Result.result(400, "分值不能为空", 0L, null);
            }

            // 验证选择题的选项数据
            if ("SINGLE_CHOICE".equals(question.getType()) || "MULTIPLE_CHOICE".equals(question.getType())) {
                if (question.getOptions() == null || question.getOptions().trim().isEmpty()) {
                    return Result.result(400, "选择题选项不能为空", 0L, null);
                }
                // 验证options是否为有效的JSON格式
                try {
                    // 这里可以添加更详细的options验证逻辑
                    if (question.getOptions().length() < 10) { // 简单的长度检查
                        return Result.result(400, "选择题选项数据不完整", 0L, null);
                    }
                } catch (Exception e) {
                    return Result.result(400, "选择题选项格式错误", 0L, null);
                }
            }

            // 处理题库题目（前端发送-1表示题库题目）
            if (question.getExamId() != null && question.getExamId() == -1) {
                question.setExamId(null);
            }
            question.setCreateTime(LocalDateTime.now());

            boolean success = questionService.save(question);
            if (success) {
                return Result.suc(question);
            } else {
                return Result.result(500, "保存到题库失败", 0L, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "保存到题库时发生错误：" + e.getMessage(), 0L, null);
        }
    }

    //从题库添加到考试
    @PostMapping("/addToExam")
    public Result addToExam(@RequestBody HashMap<String, Object> params){
        try {
            Integer questionId = (Integer) params.get("questionId");
            Integer examId = (Integer) params.get("examId");
            Integer orderNum = (Integer) params.get("orderNum");

            System.out.println("addToExam接口调用，参数: questionId=" + questionId + ", examId=" + examId + ", orderNum=" + orderNum);

            if (questionId == null || examId == null) {
                return Result.result(400, "题目ID和考试ID不能为空", 0L, null);
            }

            // 获取题库题目
            Question bankQuestion = questionService.getById(questionId);
            if (bankQuestion == null) {
                return Result.result(400, "题库题目不存在，ID: " + questionId, 0L, null);
            }

            if (bankQuestion.getExamId() != null) {
                return Result.result(400, "该题目不是题库题目，examId: " + bankQuestion.getExamId(), 0L, null);
            }

            // 创建考试题目（复制题库题目）
            Question examQuestion = new Question();
            examQuestion.setExamId(examId);
            examQuestion.setType(bankQuestion.getType());
            examQuestion.setContent(bankQuestion.getContent());
            examQuestion.setOptions(bankQuestion.getOptions());
            examQuestion.setAnswer(bankQuestion.getAnswer());
            examQuestion.setScore(bankQuestion.getScore());
            examQuestion.setOrderNum(orderNum != null ? orderNum : 0);
            examQuestion.setCreateTime(LocalDateTime.now());

            boolean success = questionService.save(examQuestion);
            if (success) {
                return Result.suc(examQuestion);
            } else {
                return Result.result(500, "添加到考试失败", 0L, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "添加到考试时发生错误：" + e.getMessage(), 0L, null);
        }
    }

    //新增
    @PostMapping("/save")
    public Result save(@RequestBody Question question){
        try {
            System.out.println("题目保存接口调用，接收到的数据: " + question);
            System.out.println("examId: " + question.getExamId() + " (类型: " + (question.getExamId() != null ? question.getExamId().getClass() : "null") + ")");
            System.out.println("type: " + question.getType());
            System.out.println("content: " + question.getContent());
            System.out.println("answer: " + question.getAnswer());
            System.out.println("score: " + question.getScore());

            // 基本验证
            if (question.getContent() == null || question.getContent().trim().isEmpty()) {
                return Result.result(400, "题目内容不能为空", 0L, null);
            }
            if (question.getType() == null || question.getType().trim().isEmpty()) {
                return Result.result(400, "题目类型不能为空", 0L, null);
            }
            if (question.getAnswer() == null || question.getAnswer().trim().isEmpty()) {
                return Result.result(400, "参考答案不能为空", 0L, null);
            }

            question.setCreateTime(LocalDateTime.now());
            if(question.getScore() == null){
                question.setScore(new java.math.BigDecimal("5.00"));
            }
            if(question.getOrderNum() == null){
                question.setOrderNum(0);
            }

            boolean success = questionService.save(question);
            if (success) {
                return Result.suc(question);
            } else {
                return Result.result(500, "保存题目失败", 0L, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "保存题目时发生错误：" + e.getMessage(), 0L, null);
        }
    }

    //批量新增
    @PostMapping("/saveBatch")
    public Result saveBatch(@RequestBody List<Question> questions){
        for(Question question : questions){
            if(question.getCreateTime() == null){
                question.setCreateTime(LocalDateTime.now());
            }
            if(question.getScore() == null){
                question.setScore(new java.math.BigDecimal("5.00"));
            }
            if(question.getOrderNum() == null){
                question.setOrderNum(0);
            }
        }
        return questionService.saveBatch(questions)?Result.suc():Result.fail();
    }

    //更新
    @PostMapping("/update")
    public Result update(@RequestBody Question question){
        try {
            if (question.getId() == null) {
                return Result.result(400, "题目ID不能为空", 0L, null);
            }

            // 数据验证
            if (question.getContent() == null || question.getContent().trim().isEmpty()) {
                return Result.result(400, "题目内容不能为空", 0L, null);
            }
            if (question.getType() == null || question.getType().trim().isEmpty()) {
                return Result.result(400, "题目类型不能为空", 0L, null);
            }
            if (question.getAnswer() == null || question.getAnswer().trim().isEmpty()) {
                return Result.result(400, "参考答案不能为空", 0L, null);
            }
            if (question.getScore() == null) {
                return Result.result(400, "分值不能为空", 0L, null);
            }

            // 验证选择题的选项数据
            if ("SINGLE_CHOICE".equals(question.getType()) || "MULTIPLE_CHOICE".equals(question.getType())) {
                if (question.getOptions() == null || question.getOptions().trim().isEmpty()) {
                    return Result.result(400, "选择题选项不能为空", 0L, null);
                }
                // 验证options是否为有效的JSON格式
                try {
                    // 这里可以添加更详细的options验证逻辑
                    if (question.getOptions().length() < 10) { // 简单的长度检查
                        return Result.result(400, "选择题选项数据不完整", 0L, null);
                    }
                } catch (Exception e) {
                    return Result.result(400, "选择题选项格式错误", 0L, null);
                }
            }

            // 处理题库题目（前端发送-1表示题库题目）
            if (question.getExamId() != null && question.getExamId() == -1) {
                question.setExamId(null);
            }

            boolean success = questionService.updateById(question);
            if (success) {
                return Result.suc(question);
            } else {
                return Result.result(500, "更新题目失败，可能题目不存在", 0L, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "更新题目时发生错误：" + e.getMessage(), 0L, null);
        }
    }

    //删除
    @GetMapping("/del")
    public Result del(Integer id){
        try {
            if (id == null) {
                return Result.result(400, "题目ID不能为空", 0L, null);
            }

            boolean success = questionService.removeById(id);
            if (success) {
                return Result.suc();
            } else {
                return Result.result(500, "删除题目失败，可能题目不存在", 0L, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "删除题目时发生错误：" + e.getMessage(), 0L, null);
        }
    }

    //分页查询
    @PostMapping("/listpageC1")
    public Result listpageC1(@RequestBody QueryPageParam query){
        HashMap<String, Object> param = query.getParam();
        Object examIdObj = param.get("examId");
        String type = (String)param.get("type");
        String content = (String)param.get("content");

        Page<Question> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        LambdaQueryWrapper<Question> lambdaQueryWrapper = new LambdaQueryWrapper<>();

        if (examIdObj != null && StringUtils.isNotBlank(examIdObj.toString())){
            try {
                lambdaQueryWrapper.eq(Question::getExamId, Integer.parseInt(examIdObj.toString()));
            } catch (NumberFormatException e) {
                // 忽略解析错误
            }
        }
        if (StringUtils.isNotBlank(type)){
            lambdaQueryWrapper.eq(Question::getType, type);
        }
        if (StringUtils.isNotBlank(content)){
            lambdaQueryWrapper.like(Question::getContent, content);
        }
        lambdaQueryWrapper.orderByAsc(Question::getOrderNum);
        lambdaQueryWrapper.orderByDesc(Question::getCreateTime);

        IPage<Question> result = questionService.pageCC(page, lambdaQueryWrapper);
        System.out.println("total=="+result.getTotal());

        return Result.suc(result.getRecords(), result.getTotal());
    }
}