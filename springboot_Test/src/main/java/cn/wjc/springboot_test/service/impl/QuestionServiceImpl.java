package cn.wjc.springboot_test.service.impl;

import cn.wjc.springboot_test.entity.Question;
import cn.wjc.springboot_test.mapper.QuestionMapper;
import cn.wjc.springboot_test.service.QuestionService;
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
public class QuestionServiceImpl extends ServiceImpl<QuestionMapper, Question> implements QuestionService {

    @Resource
    private QuestionMapper questionMapper;

    @Override
    public IPage<Question> pageCC(IPage<Question> page, Wrapper<Question> wrapper) {
        return questionMapper.pageCC(page, wrapper);
    }
}