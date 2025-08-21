<template>
    <div class="login-container">
        <div class="login-box">
            <el-form ref="formRef" :rules="data.rules" :model="data.form">
                <div class="login-title">登录</div>
                <el-form-item class="input-group" prop="username">
                    <el-input size="large" v-model="data.form.username" placeholder="用户名" prefix-icon="User" />
                </el-form-item>
                <el-form-item class="input-group" prop="password">
                    <el-input show-password size="large" v-model="data.form.password" placeholder="密码"
                        prefix-icon="Lock" />
                </el-form-item>
                <el-form-item class="input-group" prop="role">
                    <el-select v-model="data.form.role" style="width: 100%" size="large">
                        <el-option value="ADMIN" label="管理员"></el-option>
                        <el-option value="USER" label="用户"></el-option>
                    </el-select>
                </el-form-item>
                <div style="margin-bottom: 20px">
                    <el-button @click="login" size="large" style="width: 100%" type="primary">登 录</el-button>
                </div>
                <div style="text-align: right; margin-top: 20px">
                    还没有账号?请<a style="color: #4092fb;text-decoration: none" href="/register">注册</a>
                </div>
            </el-form>
        </div>
    </div>
</template>

<script setup>
    import { reactive, ref } from "vue";
    import { User, Lock } from "@element-plus/icons-vue"
    import request from "@/utils/request.js";
    import { ElMessage } from "element-plus";
    
    const data = reactive({
        form: { role: "ADMIN" },
        rules: {
            username: [
                { required: true, message: "请输入账号", trigger: "blur" }
            ],
            password: [
                { required: true, message: "请输入密码", trigger: "blur" }
            ],
        }
    })
    const formRef = ref()

    const login = () => {
        formRef.value.validate(async (valid) => {
            if (valid) {
                request.post("/login", data.form).then((res) => {
                    if (res.code === "200") {
                        localStorage.setItem('demo-user', JSON.stringify(res.data))
                        console.log(res.data)
                        ElMessage.success('登录成功')
                        setTimeout( () =>{
                            location.href = "/front/home";
                        },500) 
                    } else if (res.code === "400") {
                        ElMessage.error(res.msg)
                    }
                })
            }
        })
    }
</script>

<style scoped>
    .login-container {
        height: 100vh;
        overflow: hidden;
        background-image: url("@/assets/login.png");
        background-size: cover;
        background-position: 0;
    }

    .login-box {
        width: 30%;
        height: 50%;
        align-items: center;
        margin-top: 150px;
        padding: 40px;
        left: 150px;
        position: absolute;
        background: rgba(255, 255, 255, 0.25);
        border-radius: 20px;
        box-shadow: 0 15px 35px rgba(0, 0, 0, 0.2), 0 5px 15px rgba(0, 0, 0, 0.1);
        backdrop-filter: blur(5px);
        border: 1px solid rgba(255, 255, 255, 0.3);
        transform: translateY(0);
        transition: all 0.3s ease;
    }

    .login-box:hover {
        transform: translateY(-5px);
        box-shadow: 0 20px 40px rgba(0, 0, 0, 0.25),
            0 10px 20px rgba(0, 0, 0, 0.15);
    }

    .login-title {
        color: #2c3e50;
        text-align: center;
        margin-bottom: 30px;
        font-size: 24px;
        font-weight: 600;
    }

    .input-group {
        margin-bottom: 20px;
        position: relative;
    }
</style>