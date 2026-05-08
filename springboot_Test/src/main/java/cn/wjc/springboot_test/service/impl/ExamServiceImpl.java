package cn.wjc.springboot_test.service.impl;

import cn.wjc.springboot_test.entity.Exam;
import cn.wjc.springboot_test.mapper.ExamMapper;
import cn.wjc.springboot_test.service.ExamService;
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
public class ExamServiceImpl extends ServiceImpl<ExamMapper, Exam> implements ExamService {

    @Resource
    private ExamMapper examMapper;

    @Override
    public IPage<Exam> pageCC(IPage<Exam> page, Wrapper<Exam> wrapper) {
        return examMapper.pageCC(page, wrapper);
    }
}

