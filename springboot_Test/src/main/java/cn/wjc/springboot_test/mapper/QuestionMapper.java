package cn.wjc.springboot_test.mapper;

import cn.wjc.springboot_test.entity.Question;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author wjc
 * @since 2025-01-XX
 */
@Mapper
public interface QuestionMapper extends BaseMapper<Question> {

    IPage<Question> pageCC(IPage<Question> page, @Param(Constants.WRAPPER) Wrapper<Question> wrapper);
}