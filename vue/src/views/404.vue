<template>
  <div style="text-align: center">
    <img src="../assets/very_sorry.png" alt="">
    <div>
      <el-button type="primary" @click="router.back()" style="width: 150px;height: 60px;font-size: 40px">
        back
      </el-button>
    </div>
  </div>
</template>
<script setup>
  import router from "@/router/index.js";
</script>