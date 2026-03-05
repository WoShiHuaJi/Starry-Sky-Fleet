<template>
    <div class="card" style="width: 50%;">
        <div style="font-size: 16px;">修改密码</div>
        <el-form ref="formRef" :rules="data.rules" :model="data.user" label-position="left" label-width=auto
            style="padding: 20px 0px 0px 20px;">
            <el-form-item label="原密码" prop="password">
                <el-input style="width: 212px;" size="large" show-password="" v-model="data.user.password"
                    autocomplete="off" prefix-icon="Lock" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
                <el-input style="width: 212px;" size="large" show-password="" v-model="data.user.newPassword"
                    autocomplete="off" prefix-icon="Lock" />
            </el-form-item>
            <el-form-item label="确认密码" prop="new2Password">
                <el-input style="width: 212px;" size="large" show-password="" v-model="data.user.new2Password"
                    autocomplete="off" prefix-icon="Lock" />
            </el-form-item>
        </el-form>
        <div style="text-align: center;">
            <el-button @click="updatePassword" type="primary" style="padding: 20px 30px;">保存</el-button>
        </div>
    </div>
</template>
<script setup>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import { reactive, ref } from 'vue';
const data = reactive({
    user: {
        ...JSON.parse(localStorage.getItem('code_user') || '{}'),
        password: '',        // 清空原密码
    },
    rules: {
        password: [{ required: true, message: "请输入原密码", trigger: 'blur' }],
        newPassword: [{ required: true, message: "请输入新密码", trigger: 'blur' }],
        new2Password: [{ required: true, message: "确认新密码", trigger: 'blur' }],
    }

})
const formRef = ref()

const updatePassword = () => {
    formRef.value.validate(valid => {
        if (valid) {
            request.post('/updatePassword', data.user).then(res => {
                if (res.code === '200') {
                    ElMessage.success('修改成功')
                    setInterval(() => {
                        localStorage.removeItem('code_user')
                        location.href = '/login'
                    },3000)
                } else {
                    ElMessage.error(res.msg)
                }
            })
        }
    })
}
</script>