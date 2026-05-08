package cn.wjc.springboot_test.controller;


import cn.wjc.springboot_test.common.QueryPageParam;
import cn.wjc.springboot_test.common.Result;
import cn.wjc.springboot_test.entity.User;
import cn.wjc.springboot_test.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author wjc
 * @since 2025-09-03
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public List<User> list(){
        return userService.list();
    }
    @GetMapping("/findByNo")
    public Result findByNo(@RequestParam String no){
        List<User> list = userService.lambdaQuery().eq(User::getNo,no).list();
        return list.size()>0?Result.suc(list):Result.fail();
    }

    //新增
    @PostMapping("/save")
    public Result save(@RequestBody User user){
        return userService.save(user)?Result.suc():Result.fail();
    }
    //更新
    @PostMapping("/update")
    public Result update(@RequestBody User user){
        return userService.updateById(user)?Result.suc():Result.fail();
    }
    //修改
    @PostMapping("/mod")
    public boolean mod(@RequestBody User user){
        return userService.updateById(user);
    }
    //新增或修改
    @PostMapping("/saveOrMod")
    public boolean saveOrMod(@RequestBody User user){
        return userService.saveOrUpdate(user);
    }
    //删除
    @GetMapping("/del")
    public Result del(Integer id){
        return userService.removeById(id)?Result.suc():Result.fail();
    }
    //查询
    @PostMapping("/listp")
    public Result  listp(@RequestBody User user){
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(StringUtils.isNotBlank(user.getName())){
            lambdaQueryWrapper.like(User::getName,user.getName());
        }
        return Result.suc(userService.list(lambdaQueryWrapper));
    }
//登录
@PostMapping("/login")
public Result login(@RequestBody HashMap<String, Object> params){
        String no = (String)params.get("no");
        String password = (String)params.get("password");
        String roleType = (String)params.get("roleType");

        List<User> userList = userService.lambdaQuery()
                .eq(User::getNo, no)
                .eq(User::getPassword, password)
                .eq(User::getIsvalid, "Y")  // 只允许有效用户登录
                .list();
        
        if(userList.size()>0){
            User loginUser = userList.get(0);

            // 创建返回结果对象
            HashMap<String, Object> result = new HashMap<>();
            result.put("user",loginUser);

            // 根据登录类型验证角色
            if("superAdmin".equals(roleType)){
                // 超级管理员登录：只允许roleId=0
                if(loginUser.getRoleId() != null && loginUser.getRoleId() == 0){
                    result.put("redirectPath","/Index");
                    result.put("roleName","超级管理员");
                    result.put("permissions",new String[]{
                            "user_manage_full","system_config","exam_manage",
                            "score_manage","admin_manage"
                    });
                    return Result.suc(result);
                }else{
                    return Result.result(403, "只有超级管理员可以登录", 0L, null);
                }
            }else if("admin".equals(roleType)) {
                // 管理员登录：允许roleId=0或1
                if (loginUser.getRoleId() != null &&
                    (loginUser.getRoleId() == 0 || loginUser.getRoleId() == 1)) {
                    result.put("redirectPath", "/Index");
                    result.put("roleName", loginUser.getRoleId() == 0 ? "超级管理员" : "管理员");

                    // 根据角色设置权限
                    if (loginUser.getRoleId() == 0) {
                        result.put("permissions", new String[]{
                                "user_manage_full", "system_config", "exam_manage",
                                "score_manage", "user_manage_student"
                        });
                    } else {
                        result.put("permissions", new String[]{
                                "exam_manage", "score_manage", "user_manage_student"
                        });
                    }
                    return Result.suc(result);
                } else {
                    return Result.result(403, "该账号不是管理员，无法登录管理员页面", 0L, null);
                }
            } else if ("user".equals(roleType)) {
                //学生登录：只允许roleId=2
                if (loginUser.getRoleId() != null && loginUser.getRoleId() == 2) {
                    result.put("redirectPath", "/StudentIndex");
                    result.put("roleName", "学生");
                    result.put("permissions", new String[]{
                            "take_exam","view_scores","view_profile"
                    });
                    return Result.suc(result);
                }else {
                    return Result.result(403, "该账号不是学生，无法登录学生页面", 0L, null);
                }
            }
        }
        return Result.result(400, "账号或密码错误", 0L, null);
    }

    //登出
    @PostMapping("/logout")
    public Result logout() {
        return Result.suc("登出成功");
    }

    //学生注册
    @PostMapping("/register")
    public Result register(@RequestBody User user){
        // 验证必填字段
        if(StringUtils.isBlank(user.getNo()) || StringUtils.isBlank(user.getPassword()) 
           || StringUtils.isBlank(user.getName())){
            return Result.result(400,"账号、密码和姓名不能为空",0L,null);
        }

        // 检查账号是否已存在
        List<User> existUsers = userService.lambdaQuery()
                .eq(User::getNo, user.getNo())
                .list();

        if(existUsers.size() > 0){
            return Result.result(400,"账号已被注册",0L,null);
        }

        // 强制设置为学生角色
        user.setRoleId(2);
        user.setIsvalid("Y");

        // 保存用户
        boolean success = userService.save(user);
        if(success){
            return Result.suc("注册成功");
        }else{
            return Result.result(400,"注册失败，请重试",0L,null);
        }
    }

    @PostMapping("/listpage")
    public Result listpage(@RequestBody QueryPageParam query){
        HashMap<String, Object> param = query.getParam();
        String name = (String)param.get("name");

        Page<User> page = new Page<>();
        page.setCurrent(query.getPageNum());//第几页
        page.setSize(query.getPageSize());
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();

        if (StringUtils.isNotBlank(name)){
            lambdaQueryWrapper.like(User::getName,name);
        }

        IPage<User> result = userService.pageCC(page,lambdaQueryWrapper);
        System.out.println("total=="+result.getTotal());

        return Result.suc(result.getRecords(), result.getTotal());
    }
    @PostMapping("/listpageC")
    public List<User>  listpageC(@RequestBody QueryPageParam query){
        HashMap<String, Object> param = query.getParam();
        String name = (String) param.get("name");
        System.out.println("name===" + name);
        Page<User> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        IPage<User> result = userService.pageC(page);
        System.out.println("total=="+result.getTotal());

        return result.getRecords();
    }
    @PostMapping("/listpageC1")
    public Result  listpageC1(@RequestBody QueryPageParam query){
        HashMap<String, Object> param = query.getParam();
        String name = (String)param.get("name");
        String sex =(String)param.get("sex");
        String roleId = (String)param.get("roleId");

        Page<User> page = new Page<>();
        page.setCurrent(query.getPageNum());
        page.setSize(query.getPageSize());
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(name)){
            lambdaQueryWrapper.like(User::getName,name);
        }
        if (StringUtils.isNotBlank(sex)){
            lambdaQueryWrapper.eq(User::getSex,sex);
        }
        if (StringUtils.isNotBlank(roleId)){
            try {
                Integer roleIdInt = Integer.parseInt(roleId);
                lambdaQueryWrapper.eq(User::getRoleId, roleIdInt);
            } catch (NumberFormatException e) {
                // 如果转换失败，忽略该过滤条件
            }
        }

        IPage<User> result = userService.pageCC(page,lambdaQueryWrapper);
        System.out.println("total=="+result.getTotal());

        return Result.suc(result.getRecords(),result.getTotal());
    }
}
