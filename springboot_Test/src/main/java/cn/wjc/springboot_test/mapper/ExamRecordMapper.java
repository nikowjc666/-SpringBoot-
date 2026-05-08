package cn.wjc.springboot_test.mapper;

import cn.wjc.springboot_test.entity.ExamRecord;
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
public interface ExamRecordMapper extends BaseMapper<ExamRecord> {

    IPage<ExamRecord> pageCC(IPage<ExamRecord> page, @Param(Constants.WRAPPER) Wrapper<ExamRecord> wrapper);
}

