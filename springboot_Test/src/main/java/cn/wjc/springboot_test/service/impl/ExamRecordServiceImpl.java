package cn.wjc.springboot_test.service.impl;

import cn.wjc.springboot_test.entity.ExamRecord;
import cn.wjc.springboot_test.mapper.ExamRecordMapper;
import cn.wjc.springboot_test.service.ExamRecordService;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author wjc
 * @since 2025-01-XX
 */
@Service
public class ExamRecordServiceImpl extends ServiceImpl<ExamRecordMapper, ExamRecord> implements ExamRecordService {

    @Resource
    private ExamRecordMapper examRecordMapper;

    @Override
    public IPage<ExamRecord> pageCC(IPage<ExamRecord> page, Wrapper<ExamRecord> wrapper) {
        return examRecordMapper.pageCC(page, wrapper);
    }
}

