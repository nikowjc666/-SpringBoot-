package cn.wjc.springboot_test.mapper;

import cn.wjc.springboot_test.entity.ExamStudent;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 考试学生关联表 Mapper 接口
 * </p>
 *
 * @author wjc
 * @since 2026-02-24
 */
@Mapper
public interface ExamStudentMapper extends BaseMapper<ExamStudent> {

}

