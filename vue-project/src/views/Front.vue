<template>
    <!--菜单区域-->
    <div class="common-layout" style="background-color: #e8ebf2; min-height: 800px;min-width: 960px;">
        <div>
            <el-menu router :default-active="$route.path" class="el-menu-demo" mode="horizontal" :ellipsis="false">
                <el-menu-item index="/front/home">
                    <el-icon>
                        <House />
                    </el-icon>
                    <span>首页</span>
                </el-menu-item>
                <el-menu-item index="/front/guide">游戏攻略</el-menu-item>
                <el-menu-item index="/front/market">神韵商店</el-menu-item>
                <el-menu-item index="/front/eve-market">EVE市场</el-menu-item>
                <div
                    style="width:fit-content;padding-right: 20px;display: flex;align-items: center;border-bottom: 1px solid #ddd;margin-left: auto;">
                    <el-dropdown>
                        <div style="display: flex;align-items: center;outline: none !important;
    border: none !important;">
                            <img v-if="data.user?.avatar" style="width: 30px;height: 30px;border-radius: 50%;"
                                :src="data.user?.avatar" />
                            <img v-else style="width: 30px;height: 30px;border-radius: 50%;"
                                src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" alt="">
                            <span style="margin-left:5px ;">{{ data.user?.name }}</span>
                        </div>
                        <template #dropdown>
                            <el-dropdown-menu>
                                <el-dropdown-item @click="router.push('/manager/person')">个人信息</el-dropdown-item>
                                <el-dropdown-item
                                    @click="router.push('/manager/updatePassword')">修改密码</el-dropdown-item>
                                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
                            </el-dropdown-menu>
                        </template>
                    </el-dropdown>

                </div>
            </el-menu>
        </div>
        <!--菜单区域结束-->

        <!--数据渲染区域开始---->
        <div style="flex: 1;width: 100%;margin: auto;background-color: #f2f4ff;">
            <RouterView @updateUser="updateUser" />
        </div>
        <!--数据渲染区域结束-->
    </div>
</template>
<script setup>
import request from '@/utils/request';
import { reactive } from 'vue';
import { ElMessage } from 'element-plus';
import { useRouter } from 'vue-router';


const router = useRouter();

const data = reactive({
    user: JSON.parse(localStorage.getItem('code_user') || "{}"),
    introductionData: [],
})

const loadIntroduction = () => {
    request.get("/introduction/selectAll").then(res => {
        if (res.code === '200') {
            data.introductionData = res.data
        } else {
            ElMessage.error(res.msg)
        }
    })
}
loadIntroduction()

const logout = () => {
    localStorage.removeItem('code_user')
    location.href = '/login'
}

const navTo = (url) => {
    location.href = url
}

const updateUser = () => {
    data.user = JSON.parse(localStorage.getItem("code_user") || '{}')
}

</script>

<style>

</style>