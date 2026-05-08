package cn.wjc.springboot_test.task;

import cn.wjc.springboot_test.entity.Exam;
import cn.wjc.springboot_test.service.ExamService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 考试定时任务
 * 自动检查考试时间并更新状态
 */
@Component
public class ExamScheduledTask {

    @Autowired
    private ExamService examService;

    /**
     * 每分钟执行一次，检查考试状态
     */
    @Scheduled(cron = "0 * * * * ?")
    public void checkExamStatus() {
        LocalDateTime now = LocalDateTime.now();
        
        // 1. 检查已发布的考试，如果结束时间已过，则更新为已结束
        LambdaQueryWrapper<Exam> publishedWrapper = new LambdaQueryWrapper<>();
        publishedWrapper.eq(Exam::getStatus, "PUBLISHED");
        publishedWrapper.le(Exam::getEndTime, now); // 结束时间 <= 当前时间
        
        List<Exam> expiredExams = examService.list(publishedWrapper);
        
        if (!expiredExams.isEmpty()) {
            for (Exam exam : expiredExams) {
                exam.setStatus("ENDED");
                examService.updateById(exam);
                System.out.println("考试 [" + exam.getTitle() + "] (ID:" + exam.getId() + ") 已自动结束");
            }
        }
        
        // 2. 检查草稿状态的考试，如果开始时间已到且结束时间未过，则自动发布
        LambdaQueryWrapper<Exam> draftWrapper = new LambdaQueryWrapper<>();
        draftWrapper.eq(Exam::getStatus, "DRAFT");
        draftWrapper.le(Exam::getStartTime, now); // 开始时间 <= 当前时间
        draftWrapper.gt(Exam::getEndTime, now);   // 结束时间 > 当前时间
        
        List<Exam> readyExams = examService.list(draftWrapper);
        
        if (!readyExams.isEmpty()) {
            for (Exam exam : readyExams) {
                exam.setStatus("PUBLISHED");
                examService.updateById(exam);
                System.out.println("考试 [" + exam.getTitle() + "] (ID:" + exam.getId() + ") 已自动发布");
            }
        }
    }
}

