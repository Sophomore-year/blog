<template>
    <div class="login-container">
        <div class="login-box">
            <el-form ref="formRef" :rules="data.rules" :model="data.form">
                <div class="login-title">欢迎注册</div>
                <el-form-item class="input-group" prop="username">
                    <el-input size="large" v-model="data.form.username" placeholder="请输入账号" prefix-icon="User" />
                </el-form-item>
                <el-form-item class="input-group" prop="password">
                    <el-input show-password size="large" v-model="data.form.password" placeholder="请输入密码"
                        prefix-icon="Lock" />
                </el-form-item>
                <el-form-item class="input-group" prop="confirmPassword">
                    <el-input show-password size="large" v-model="data.form.confirmPassword" placeholder="请确认密码"
                        prefix-icon="Lock" />
                </el-form-item>
                <el-form-item class="input-group" prop="role">
                    <el-select v-model="data.form.role" style="width: 100%" size="large">
                        <el-option value="USER" label="用户"></el-option>
                    </el-select>
                </el-form-item>
                <div style="margin-bottom: 20px">
                    <el-button @click="register" size="large" style="width: 100%" type="primary">注 册</el-button>
                </div>
                <div style="text-align: right; margin-top: 20px">
                    已有账号?请<a style="color: #4092fb;text-decoration: none" href="/login">登 录</a>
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

    const validatePass = (rule, value, callback) => {
        if (!value) {
            callback(new Error('请再次确认密码'));
        } else if (value !== data.form.password) {
            callback(new Error("两次输入的密码不一致"))
        } else {
            callback()
        }
    }
    const data = reactive({
        form: { role: "USER" },
        rules: {
            username: [
                { required: true, message: "请输入账号", trigger: "blur" }
            ],
            password: [
                { required: true, message: "请输入密码", trigger: "blur" }
            ],
            confirmPassword: [
                { validator: validatePass, trigger: "blur" }
            ]
        }
    })
    const formRef = ref()



    const register = () => {
        formRef.value.validate(async (valid) => {
            if (valid) {
                request.post("/register", data.form).then((res) => {
                    if (res.code === "200") {
                        ElMessage.success('注册成功')
                        setTimeout(() => {
                            location.href = "/login";
                        }, 500)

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