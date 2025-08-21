<template>
  <div>
    <!--startHead-->
    <div style="height:60px;background-color: #114b97;display:flex; align-items: center;">
      <div style="width: 200px; display: flex;align-items: center;">
        <img src="../assets/logo.png" style="width:40px; height:40px;padding-left: 10px" alt="" />
        <span style="font-size: 20px;color: white; margin-left: 5px">博客论坛管理</span>
      </div>
      
      <div style="flex: 1;"></div>
      <el-dropdown style="padding-right: 20px;">
        <div style=" display: flex;width: fit-content;align-items: center;padding-right: 10px">
          <img :src="data.user.avatar||'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'"
            style="width: 50px; height: 50px;border-radius: 50%" alt="" />
          <span style="color: white;margin-left: 5px">{{data.user.name}}</span>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="() => router.push('/front/home')">前台主页系统</el-dropdown-item>
            <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
    <!--endHead-->

    <!--startUnder-->

    <!-- startUnderLeft -->
    <div style="display: flex;">
      <div class="left" style="width: 200px;
          border-right:
          1px solid #ddd;
          min-height: calc(100vh - 60px);">
        <el-menu :default-openeds="['/manager/home']" router :default-active="router.currentRoute.value.path"
          style="border: 0">
          <el-menu-item index="/manager/home" class="no-arrow">
            <el-icon>
              <House />
            </el-icon>
            <span>系统首页</span>
          </el-menu-item>
          <el-sub-menu index="1">
            <template #title>
              <el-icon>
                <ChatDotRound />
              </el-icon>
              <span>信息管理</span>
            </template>
            <el-menu-item index="/manager/bcategories">博客分类</el-menu-item>
            <el-menu-item index="/manager/blog">博客信息</el-menu-item>
            <el-menu-item index="/manager/comment">评论信息</el-menu-item>
            <el-menu-item index="/manager/activity">活动信息</el-menu-item>
            <el-menu-item index="/manager/sign">活动报名</el-menu-item>
            <el-menu-item index="/manager/announcement">公告信息</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="2">
            <template #title>
              <el-icon>
                <User />
              </el-icon>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/manager/admin">管理员信息</el-menu-item>
            <el-menu-item index="/manager/user">用户信息</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </div>
      <!-- endUnderLeft -->

      <!-- startUnderRight -->
      <div class="right" style="flex: 1;background-color: #f8f8ff; min-height: calc(100vh - 60px);padding: 10px">
        <RouterView />
      </div>
      <!-- endUnderRight -->
    </div>
  </div>
  <!--endUnder-->
</template>
<script setup>
  import router from "@/router/index.js";
  import { ChatDotRound, DataLine, Document, House, Lock, OfficeBuilding, SwitchButton, User, UserFilled } from "@element-plus/icons-vue";
  import { reactive, ref } from "vue";
  const isCollapse = ref(false);

  const data = reactive({
    user: JSON.parse(localStorage.getItem("demo-user"))
  })

  const updateUser = () => {
    data.user = JSON.parse(localStorage.getItem("demo-user"))
  }
  const logout = () => {
    localStorage.removeItem("demo-user");
    location.href = "/login";
  }
</script>

<style>
  .el-menu-item.is-active {
    background-color: #2492ff !important;
    border: none !important;
    color: #fff !important;
  }

  .el-sub-menu__title:hover {
    background-color: #2492ff !important;
    border: none !important;
    color: #fff !important;
  }
</style>