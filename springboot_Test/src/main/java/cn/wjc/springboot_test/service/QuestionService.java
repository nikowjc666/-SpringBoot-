package cn.wjc.springboot_test.service;

import cn.wjc.springboot_test.entity.Question;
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
public interface QuestionService extends IService<Question> {

    IPage<Question> pageCC(IPage<Question> page, Wrapper<Question> wrapper);
}