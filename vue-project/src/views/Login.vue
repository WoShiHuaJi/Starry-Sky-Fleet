<template>
    <div class="bg">
        <div class="bgBox">
            <el-form ref="formRef" :model="data.form" :rules="data.rules" label-position="left" label-width=auto>
                <div style="margin: 20px 0;text-align: center;font-weight: bold;font-size: 24px;">欢 迎 登 录</div>
                <el-form-item label="账号" prop="username">
                    <el-input style="width: 212px;" size="large" v-model="data.form.username" autocomplete="off" prefix-icon="User" />
                </el-form-item>
                <el-form-item label="密码" prop="password">
                    <el-input style="width: 212px;" size="large" show-password="" v-model="data.form.password" autocomplete="off"
                        prefix-icon="Lock" />
                </el-form-item>
                <el-form-item size="large" label="账号类型"  prop="role">
                    <el-select style="width: 212px;" v-model="data.form.role">
                        <el-option label="管理员" value="ADMIN"></el-option>
                        <el-option label="普通用户" value="USER"></el-option>
                    </el-select>
                </el-form-item>
                <div style="margin-bottom: 13px;margin-top: 20px;">
                    <el-button style="width: 100%;" size="large" type="primary" @click="login">登录</el-button>
                </div>
                <div class="regsiter">
                    <a href="/register">没有账号？立即注册</a>
                </div>
            </el-form>
        </div>
    </div>
</template>
<script setup>
import router from '@/router';
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import { reactive, ref } from 'vue';

const login = () => {
    formRef.value.validate((valid) => {
        if (valid) {
            request.post('/login', data.form).then(res => {
                if (res.code === '200') {
                    // 存储用户信息
                    localStorage.setItem('code_user', JSON.stringify(res.data || {}))
                    ElMessage.success("登录成功")
                    // router.push('/')
                    if("USER" === res.data.role){
                        location.href = '/front/home'
                    }else{
                        router.push('/')
                    }
                } else {
                    ElMessage.error(res.msg)
                }
            })
        }
    })

}

const formRef = ref()

const data = reactive({
    form: {role:'ADMIN'},
    rules: {
        username: [
            { required: true, message: "请输入账号", trigger: 'blur' },
            { min: 3, message: '用户名不小于3位', trigger: 'blur' }
        ],
        password: [{ required: true, message: "请输入密码", trigger: 'blur' },
        { min: 3, message: '密码不小于3位', trigger: 'blur' }
        ],
    }
})
</script>
<style scoped>
.bg {
    height: 100vh;
    display: flex;
    justify-content: center;
    overflow: hidden;
    align-items: center;
    background-image: url("@/assets/img/background.jpg");
    background-size: cover;
    background-position: 20% 80%;
}

.bgBox {
    width: 300px;
    height: 340px;
    background-color: rgba(255, 255, 255, 0.6);
    border-radius: 5px;
    box-shadow: 0 0 10 rgba(0, 0, 0, 0.1);
    padding: 10px;
}

.regsiter {
    text-align: center;

}

.regsiter>a {
    color: rgba(100, 100, 100);
    text-decoration: none;
    ;
}

.regsiter>a:hover {
    color: #66CCFF;
}

@media (min-width: 768px) {
    .bd-placeholder-img-lg {
        font-size: 3.5rem;
    }
}
</style>
