package cn.wjc.springboot_test.service;

import cn.wjc.springboot_test.entity.ExamRecord;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author wjc
 * @since 2025-01-XX
 */
public interface ExamRecordService extends IService<ExamRecord> {

    IPage<ExamRecord> pageCC(IPage<ExamRecord> page, Wrapper<ExamRecord> wrapper);
}

