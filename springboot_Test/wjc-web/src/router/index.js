import VueRouter from "vue-router";

// 路由守卫函数
function checkAuth(to, from, next) {
    const curUser = sessionStorage.getItem("CurUser");
    if (!curUser) {
        // 未登录，跳转到登录页
        next('/');
        return;
    }

    const user = JSON.parse(curUser);

    // 检查页面权限
    if (to.meta.roles && !to.meta.roles.includes(user.roleId)) {
        // 根据用户角色跳转到对应的首页
        if (user.roleId === 0 || user.roleId === 1) {
            next('/Index'); // 管理员跳转到管理员首页
        } else if (user.roleId === 2) {
            next('/StudentIndex'); // 学生跳转到学生首页
        } else {
            next('/'); // 其他情况跳转到登录页
        }
        return;
    }
    next();
}

const routes=[
    {
        path: '/',
        name: 'login',
        component:()=>import('../components/Login')
    },
    {
        path: '/register',
        name: 'register',
        component:()=>import('../components/Register')
    },
    {
        path: '/Index',
        name: 'index',
        component:()=>import('../components/Index'),
        meta:{
            requiresAuth: true,
            rules:[0,1]
        },
        children:[
            {
                path: 'ProfilePage',
                name: 'profile',
                meta: {
                    title:'个人中心',
                    roles:[0,1,2]
                },
                component:()=>import('../components/Profile')
            },
            {
                path: 'Admin',
                name: 'admin',
                meta: {
                    title:'管理员管理',
                    roles: [0] //只允许超级管理员
                },
                component:()=>import('../components/admin/AdminManage')
            },
            {
                path: 'User',
                name: 'user',
                meta: {
                    title:'用户管理',
                    roles:[0,1] //允许管理员与超级管理员
                },
                component:()=>import('../components/user/UserManage')
            },
            {
                path: 'Exam',
                name: 'examManage',
                meta: {
                    title:'考试管理',
                    roles:[0,1]
                },
                component:()=>import('../components/exam/ExamManage')
            },
            {
                path: 'ExamCreate',
                name: 'examCreate',
                meta: {
                    title:'考试创建',
                    roles:[0,1]
                },
                component:()=>import('../components/exam/ExamCreate')
            },
            {
                path: 'ExamRecord',
                name: 'examRecord',
                meta: {
                    title:'考试记录',
                    roles:[0,1]
                },
                component:()=>import('../components/exam/ExamRecord')
            },
            {
                path: 'Question',
                name: 'questionManage',
                meta: {
                    title:'题目管理',
                    roles:[0,1]
                },
                component:()=>import('../components/question/QuestionManage.vue')
            },
            {
                path: 'QuestionBank',
                name: 'questionBank',
                meta: {
                    title:'题库管理',
                    roles:[0,1]
                },
                component:()=>import('../components/question/QuestionBank.vue')
            },
            {
                path: 'ExamStudent',
                name: 'examStudent',
                meta: {
                    title:'学生分配',
                    roles:[0,1]
                },
                component:()=>import('../components/exam/ExamAssignStudents.vue')
            }

        ]
    },
    {
        path:"/StudentIndex",
        name:"studentIndex",
        component:()=> import('../components/student/StudentIndex.vue'),
        meta:{
            requiresAuth: true,
            roles:[2]//只允许学生
        },
        children: [
            {
                path: 'StudentProfile',
                name: 'studentProfile',
                meta: {
                    title: '个人中心',
                    roles: [2]
                },
                component: () => import('../components/student/StudentProfile.vue')
            },
            {
                path: 'StudentExams',
                name: 'studentExams',
                meta: {
                    title: '我的考试',
                    roles: [2]
                },
                component: () => import('../components/student/StudentExams.vue')
            },
            {
                path: 'StudentScores',
                name: 'studentScores',
                meta: {
                    title: '我的成绩',
                    roles: [2]
                },
                component: () => import('../components/student/StudentScores.vue')
            }
        ]
            },
            {
        path: '/exam-taking',
                name: 'examTaking',
        component: () => import('../components/ExamTaking'),
                meta: {
            requiresAuth: true,
                    roles: [2]
            }
    }
]
const router = new VueRouter({
    mode:'history',
    routes
})
router.beforeEach((to, from, next) => {
    if (to.meta.requiresAuth) {
        checkAuth(to, from, next);
    } else {
        next();
    }
});

// 捕获重复导航错误（全局处理）
const originalPush = VueRouter.prototype.push;
VueRouter.prototype.push = function push(location) {
    return originalPush.call(this, location).catch(err => {
        // 忽略重复导航错误
        if (err.name !== 'NavigationDuplicated') {
            return Promise.reject(err);
        }
    });
};

export default router