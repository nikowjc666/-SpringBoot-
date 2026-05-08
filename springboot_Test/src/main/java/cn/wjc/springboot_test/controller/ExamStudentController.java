package cn.wjc.springboot_test.controller;

import cn.wjc.springboot_test.common.Result;
import cn.wjc.springboot_test.entity.User;
import cn.wjc.springboot_test.service.ExamStudentService;
import cn.wjc.springboot_test.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 考试学生关联表 前端控制器
 * </p>
 *
 * @author wjc
 * @since 2026-02-25
 */
@RestController
@RequestMapping("/examStudent")
public class ExamStudentController {

    @Autowired
    private ExamStudentService examStudentService;

    @Autowired
    private UserService userService;

    /**
     * 为考试分配学生
     */
    @PostMapping("/assignStudents")
    public Result assignStudents(@RequestBody Map<String, Object> params) {
        try {
            
            Integer examId = Integer.parseInt(params.get("examId").toString());
            Integer teacherId = Integer.parseInt(params.get("teacherId").toString());
            List<Integer> studentIds = (List<Integer>) params.get("studentIds");

            if (examId == null || teacherId == null) {
                return Result.result(400, "参数不完整", 0L, null);
            }

            // 允许清空学生列表
            if (studentIds == null) {
                studentIds = new java.util.ArrayList<>();
            }


            boolean success = examStudentService.assignStudentsToExam(examId, studentIds, teacherId);
            
            if (success) {
                return Result.suc("分配成功");
            } else {
                return Result.result(500, "分配失败", 0L, null);
            }
        } catch (Exception e) {
            e.printStackTrace();

            return Result.result(500, "分配学生时发生错误：" + e.getMessage(), 0L, null);
        }
    }

    /**
     * 获取考试已分配的学生ID列表
     */
    @GetMapping("/getAssignedStudents")
    public Result getAssignedStudents(@RequestParam Integer examId) {
        try {
            
            if (examId == null) {
                return Result.result(400, "考试ID不能为空", 0L, null);
            }

            List<Integer> studentIds = examStudentService.getAssignedStudentIds(examId);
            
            return Result.suc(studentIds);
        } catch (Exception e) {
            e.printStackTrace();
//            System.err.println("获取已分配学生失败: " + e.getMessage());
            return Result.result(500, "获取已分配学生失败：" + e.getMessage(), 0L, null);
        }
    }

    /**
     * 获取所有学生列表（用于分配学生时选择）
     */
    @GetMapping("/getAllStudents")
    public Result getAllStudents() {
        try {
            // 查询所有角色为学生（roleId=2）的用户
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getRoleId, 2);
            wrapper.eq(User::getIsvalid, "Y");
            List<User> students = userService.list(wrapper);

            // 转换为前端需要的格式
            List<Map<String, Object>> studentList = students.stream().map(student -> {
                Map<String, Object> map = new HashMap<>();
                map.put("key", student.getId());
                map.put("label", student.getName() + " (" + student.getNo() + ")");
                map.put("id", student.getId());
                map.put("name", student.getName());
                map.put("no", student.getNo());
                return map;
            }).collect(Collectors.toList());
            return Result.suc(studentList);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "获取学生列表失败：" + e.getMessage(), 0L, null);
        }
    }

    /**
     * 检查学生是否被分配到该考试
     */
    @GetMapping("/isStudentAssigned")
    public Result isStudentAssigned(@RequestParam Integer examId, @RequestParam Integer studentId) {
        try {
            if (examId == null || studentId == null) {
                return Result.result(400, "参数不完整", 0L, null);
            }

            boolean isAssigned = examStudentService.isStudentAssigned(examId, studentId);
            return Result.suc(isAssigned);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "检查学生分配状态失败：" + e.getMessage(), 0L, null);
        }
    }

    /**
     * 移除考试的学生分配
     */
    @PostMapping("/removeStudents")
    public Result removeStudents(@RequestBody Map<String, Object> params) {
        try {
            Integer examId = Integer.parseInt(params.get("examId").toString());
            List<Integer> studentIds = (List<Integer>) params.get("studentIds");

            if (examId == null || studentIds == null || studentIds.isEmpty()) {
                return Result.result(400, "参数不完整", 0L, null);
            }

            boolean success = examStudentService.removeStudentsFromExam(examId, studentIds);
            
            if (success) {
                return Result.suc("移除成功");
            } else {
                return Result.result(500, "移除失败", 0L, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.result(500, "移除学生时发生错误：" + e.getMessage(), 0L, null);
        }
    }
}

