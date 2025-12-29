/**
 * 批量注册用户和创建活动的脚本
 * 
 * 运行方法: node batch_create.js
 * 前提: 后端服务已启动 (localhost:8080)
 */

const API_BASE = 'http://localhost:8080/api/v1';

// 要注册的用户
const users = [
    { username: 'testuser1', password: '123456', realName: '张三', email: 'zhangsan@test.com', phone: '13800001001', gender: 1 },
    { username: 'testuser2', password: '123456', realName: '李四', email: 'lisi@test.com', phone: '13800001002', gender: 1 },
    { username: 'testuser3', password: '123456', realName: '王五', email: 'wangwu@test.com', phone: '13800001003', gender: 0 },
    { username: 'testuser4', password: '123456', realName: '赵六', email: 'zhaoliu@test.com', phone: '13800001004', gender: 1 },
    { username: 'testuser5', password: '123456', realName: '钱七', email: 'qianqi@test.com', phone: '13800001005', gender: 0 }
];

// 要创建的活动
const activities = [
    {
        title: '社区篮球友谊赛',
        categoryId: 1,
        location: '万隆社区篮球场',
        content: '亲爱的社区居民们，为增进邻里感情，促进全民健身，我们将举办一场精彩的篮球友谊赛！活动内容包括3V3篮球对抗赛、投篮比赛和技巧挑战。奖品丰富，欢迎大家踊跃参加！',
        startTime: '2025-01-05 14:00:00',
        endTime: '2025-01-05 18:00:00',
        registrationStart: '2024-12-26 00:00:00',
        registrationEnd: '2025-01-04 23:59:59',
        maxParticipants: 30,
        fee: 0
    },
    {
        title: '亲子手工DIY活动',
        categoryId: 1,
        location: '社区活动中心二楼',
        content: '周末带上您的宝贝，一起来参加有趣的亲子手工DIY活动吧！本次活动内容包括制作新年贺卡、手工折纸和创意绘画。所有材料由社区提供，完全免费！',
        startTime: '2025-01-06 09:30:00',
        endTime: '2025-01-06 11:30:00',
        registrationStart: '2024-12-26 00:00:00',
        registrationEnd: '2025-01-05 18:00:00',
        maxParticipants: 20,
        fee: 0
    },
    {
        title: '社区读书分享会',
        categoryId: 1,
        location: '社区图书馆阅览室',
        content: '热爱阅读的朋友们，我们将举办第一期社区读书分享会！本期主题是余华的《活着》。欢迎携带您喜欢的书籍前来交流！茶水点心由社区提供。',
        startTime: '2025-01-08 14:00:00',
        endTime: '2025-01-08 17:00:00',
        registrationStart: '2024-12-26 00:00:00',
        registrationEnd: '2025-01-07 20:00:00',
        maxParticipants: 25,
        fee: 0
    },
    {
        title: '社区健康义诊活动',
        categoryId: 1,
        location: '社区服务中心一楼大厅',
        content: '关爱居民健康，社区特邀请市中心医院专家团队开展免费义诊活动！义诊科室包括内科、中医科、骨科、眼科、皮肤科。请携带身份证和医保卡，先到先得！',
        startTime: '2025-01-10 08:30:00',
        endTime: '2025-01-10 12:00:00',
        registrationStart: '2024-12-26 00:00:00',
        registrationEnd: '2025-01-09 17:00:00',
        maxParticipants: 100,
        fee: 0
    },
    {
        title: '新年文艺汇演',
        categoryId: 1,
        location: '社区文化广场',
        content: '辞旧迎新，万隆社区2025年新年文艺汇演即将精彩上演！节目丰富，现场还有精美礼品和新年福袋赠送！欢迎全体居民携家人朋友共度美好新年！',
        startTime: '2025-01-01 19:00:00',
        endTime: '2025-01-01 21:30:00',
        registrationStart: '2024-12-26 00:00:00',
        registrationEnd: '2024-12-31 18:00:00',
        maxParticipants: 200,
        fee: 0
    }
];

// HTTP请求封装
async function request(url, options = {}) {
    try {
        const response = await fetch(API_BASE + url, {
            ...options,
            headers: {
                'Content-Type': 'application/json',
                ...options.headers
            }
        });
        const data = await response.json();
        return { success: response.ok, data };
    } catch (error) {
        return { success: false, error: error.message };
    }
}

// 注册用户
async function registerUser(user) {
    console.log(`注册用户: ${user.username}...`);
    const result = await request('/auth/register', {
        method: 'POST',
        body: JSON.stringify(user)
    });

    if (result.success && result.data.code === 200) {
        console.log(`✅ ${user.username} 注册成功`);
        return true;
    } else {
        console.log(`❌ ${user.username} 注册失败: ${result.data?.message || result.error}`);
        return false;
    }
}

// 登录用户
async function loginUser(username, password) {
    const result = await request('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ username, password })
    });

    if (result.success && result.data.code === 200) {
        return result.data.data.token;
    }
    return null;
}

// 创建活动
async function createActivity(token, activity) {
    console.log(`创建活动: ${activity.title}...`);
    const result = await request('/activities', {
        method: 'POST',
        headers: { 'Authorization': `Bearer ${token}` },
        body: JSON.stringify(activity)
    });

    if (result.success && result.data.code === 200) {
        console.log(`✅ ${activity.title} 创建成功`);
        return true;
    } else {
        console.log(`❌ ${activity.title} 创建失败: ${result.data?.message || result.error}`);
        return false;
    }
}

// 主函数
async function main() {
    console.log('========================================');
    console.log('  批量注册用户和创建活动');
    console.log('========================================\n');

    // 1. 注册5个用户
    console.log('--- 第一步: 注册用户 ---\n');
    for (const user of users) {
        await registerUser(user);
    }

    // 2. 用前3个用户创建活动
    console.log('\n--- 第二步: 创建活动 ---\n');

    // 用户1创建前2个活动
    const token1 = await loginUser('testuser1', '123456');
    if (token1) {
        await createActivity(token1, activities[0]);
        await createActivity(token1, activities[1]);
    } else {
        console.log('❌ testuser1 登录失败');
    }

    // 用户2创建第3、4个活动
    const token2 = await loginUser('testuser2', '123456');
    if (token2) {
        await createActivity(token2, activities[2]);
        await createActivity(token2, activities[3]);
    } else {
        console.log('❌ testuser2 登录失败');
    }

    // 用户3创建第5个活动
    const token3 = await loginUser('testuser3', '123456');
    if (token3) {
        await createActivity(token3, activities[4]);
    } else {
        console.log('❌ testuser3 登录失败');
    }

    console.log('\n========================================');
    console.log('  完成！');
    console.log('  测试账号: testuser1~5 / 123456');
    console.log('  管理员登录后可以审核这5个活动');
    console.log('========================================');
}

main().catch(console.error);
