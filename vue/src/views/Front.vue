<template>
    <div style="background-color: #e4e6eb;width: 100%;height: 100%;min-height: 100vh;">
        <div style="height:60px;background-color: #114b97;display:flex; align-items: center;">
            <div style="width: 200px; display: flex;align-items: center;">
                <img src="@/assets/logo.png" style="width:40px;padding-left: 10px" alt="" />
                <span style="font-size: 18px;color: white; margin-left: 5px">博客论坛平台</span>
            </div>

            <div style="flex: 1;">
                <div style="width: 500px; box-sizing: border-box;">
                    <el-menu router :default-active="activeIndex" class="el-menu-demo" mode="horizontal"
                        @select="handleSelect" style="box-sizing: border-box;" background-color="transparent"
                        text-color="#fff" active-text-color="#fff">
                        <el-menu-item index="/front/home">首页</el-menu-item>
                        <!-- <el-menu-item index="/front/activity">活动中心</el-menu-item> -->
                        <el-menu-item index="/front/person">个人中心</el-menu-item>
                    </el-menu>
                </div>
            </div>
            <div style="margin-right: 80px;display: flex;width: 270px;">
                <div>
                    <el-input v-model="searchKeyword" style="width: 260px;margin-right: 10px;"
                        placeholder="请输入关键字搜索"></el-input>
                </div>
                <div>
                    <el-button type="success" @click="handleSearch" style="margin-right: 10px;">搜索</el-button>
                </div>
            </div>

            <el-dropdown style="padding-right: 20px;">
                <div style=" display: flex;width: fit-content;align-items: center;padding-right: 10px">
                    <img :src="data.user.avatar||'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
                        style="width: 50px; height: 50px;border-radius: 50%" alt="" />
                    <span style="color: white;margin-left: 5px">{{data.user.name}}</span>
                </div>
                <template #dropdown>
                    <el-dropdown-menu>
                        <el-dropdown-item v-if="data.user.role=='ADMIN'"
                            @click="() => router.push('/manager/home')">后台系统</el-dropdown-item>
                        <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
                    </el-dropdown-menu>
                </template>
            </el-dropdown>

        </div>

        <div style="padding-top: 5px; margin-left: 100px; margin-right: 100px; box-sizing: border-box;">
            <RouterView />
        </div>
    </div>
</template>

<script setup>
    import { ref, reactive } from 'vue';
    import { ElMessage } from 'element-plus'
    import { useRouter } from 'vue-router';
    import request from '@/utils/request';

    const activeIndex = ref('/front/home');
    const handleSelect = (index) => {
        activeIndex.value = index;
    };

    const data = reactive({
        user: JSON.parse(localStorage.getItem("demo-user")),
    })

    // 搜索关键词（响应式变量）
    const searchKeyword = ref('');
    // 获取路由实例
    const router = useRouter();

    const handleSearch = () => {
        // 去除首尾空格（避免空关键词）
        const keyword = searchKeyword.value.trim();

        if (!keyword) {
            ElMessage.warning('请输入搜索内容');
            return;
        }

        // 跳转到搜索结果页，并传递关键词（自动编码）
        router.push({
            path: '/front/search',  // 目标路由
            query: {
                title: keyword  // 自动拼接为 ?title=用户输入的内容
            }
        });
    };


    const logout = () => {
        localStorage.removeItem("demo-user");
        location.href = "/login";
    }


</script>

<style>
    .top {
        margin-bottom: 5px;
        background-color: white;
        padding: 8px;
        border-radius: 5px;
        box-shadow: 0 0 6px rgba(0, 0, 0, 0.12);
    }


    .el-menu-item.is-active {
        background-color: #2492ff !important;
        border: none !important;
        color: #fff !important;
    }

    .el-menu-demo {
        border-bottom: none !important;
    }
</style>