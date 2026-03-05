<template>
    <div class="common-layout">
        <el-container>
            <el-header class="title" height="120px">
                <div>{{ data.introductionData.title }}</div>
                <div class="footer">
                    <img :src="data.introductionData.userAvatar" alt=""
                        style="width: 20px;height: 20px;border-radius: 50%;vertical-align: middle;">
                    <span style="font-size: 16px;vertical-align: middle;">
                        {{ data.introductionData.userName }}
                    </span>
                </div>
                <div style="display: block;" class="footer">
                    <div style="text-align: center;font-weight: bold;">文章类型:{{ data.introductionData.categoryTitle }}</div>
                    <div style="display: flex;align-items: center;justify-content: center;color: #666;">
                        发布时间:{{ data.introductionData.time }}
                    </div>
                </div>
            </el-header>
            <el-main class="content">
                <div v-html="data.introductionData.content"></div>
            </el-main>
        </el-container>
    </div>
</template>
<script setup>
import router from '@/router';
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import { reactive } from 'vue';

const data = reactive({
    user: JSON.parse(localStorage.getItem('code_user') || "{}"),
    introductionId: router.currentRoute.value.query.id,
    introductionData: {}
})

const loadIntroduction = () => {
    request.get('introduction/selectById/' + data.introductionId).then(res => {
        if (res.code === '200') {
            data.introductionData = res.data
        } else {
            ElMessage.error(res.msg)
        }
    })
}
loadIntroduction()
</script>
<style>
.title {
    margin: 20px 0;
    text-align: center;
    font-size: 30px;
    font-weight: bold;
}

.footer {
    font-size: 18px;
    font-weight: normal;
    display: flex;
    align-items: center;
    justify-content: center;
}

.content{
    padding: 0 50px;
    font-size: 20px;
}
p{
    margin: 0px;
}
</style>