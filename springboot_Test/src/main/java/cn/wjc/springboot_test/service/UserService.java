package cn.wjc.springboot_test.service;

import cn.wjc.springboot_test.entity.User;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author wjc
 * @since 2025-09-03
 */
public interface UserService extends IService<User> {

    IPage pageC(IPage<User> page);


    IPage pageCC(IPage<User> page, Wrapper wrapper);
}
