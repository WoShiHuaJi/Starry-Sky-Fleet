<template>
    <div class="bg">
        <div class="bgBox">
            <el-form status-icon ref="formRef" :model="data.form" :rules="data.rules" label-position="left"
                label-width=auto >
                <div style="margin: 5px 0 15px 0;text-align: center;font-weight: bold;font-size: 30px;">欢 迎 注 册</div>
                <el-form-item label="账号" prop="username">
                    <el-input size="large" v-model="data.form.username" autocomplete="off" />
                </el-form-item>
                <el-form-item label="密码" prop="password">
                    <el-input size="large" show-password v-model="data.form.password" autocomplete="off" />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                    <el-input size="large" show-password v-model="data.form.confirmPassword" autocomplete="off" />
                </el-form-item>
                <el-form-item label="用户名" prop="name">
                    <el-input size="large" v-model="data.form.name" autocomplete="off" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                    <el-input size="large" v-model="data.form.email" autocomplete="off" />
                </el-form-item>
                <el-form-item label="电话" prop="phone">
                    <el-input size="large" v-model="data.form.phone" autocomplete="off" />
                </el-form-item>
                <div style="margin-bottom: 13px;margin-top: 20px;">
                    <el-button style="width: 100%;" size="large" type="primary" @click="register">注册</el-button>
                </div>
                <div class="regsiter">
                    <a href="/login">已有账号？立即登录</a>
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

const register = () => {
    formRef.value.validate((valid) => {
        if (valid) {
            request.post('/register', data.form).then(res => {
                if (res.code === '200') {
                    ElMessage.success("注册成功")
                    router.push('/login')
                } else {
                    ElMessage.error(res.msg)
                }
            })
        }
    })
}

const formRef = ref()

const validatePass = (rule, value, callback) => {
    // value 表示用户输入的确认密码
    if (value !== data.form.password) {
        callback(new Error("两次密码输入不一致!"))
    } else {
        callback()
    }
}

const data = reactive({
    form: {},
    rules: {
        username: [
            { required: true, message: "请输入账号", trigger: 'blur' },
            { min: 3, message: '用户名不小于3位', trigger: 'blur' }
        ],
        password: [{ required: true, message: "请输入密码", trigger: 'blur' },
        { min: 3, message: '密码不小于3位', trigger: 'blur' }
        ],
        confirmPassword: [{ required: true, message: "请再次输入密码", trigger: 'blur' },
        { validator: validatePass, trigger: 'blur' }
        ],
        name: [{ required: true, message: "请输入用户名", trigger: 'blur' },
        { pattern: '^[a-zA-Z][a-zA-Z0-9_]{3,15}$', message: '用户名4-16位,字母开头,支持字母数字下划线', trigger: 'blur' }
        ],
        email: [{ required: true, message: "请输入邮箱", trigger: 'blur' },
        {type: 'email',message: '请输入正确的邮箱',trigger: ['blur', 'change'],
        }
        ],
        phone: [{ required: true, message: "请输入手机号", trigger: 'blur' },
        { pattern: '^1[3-9]\\d{9}$', message: '请输入正确的手机号', trigger: 'blur' }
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
    width: 320px;
    height: 510px;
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
