<template>
    <div style="width: 80%;margin: auto;padding-top: 20px;">
        <div
            style="font-size: 20px;font-weight: bold;margin-bottom: 20px;border-left: 5px solid #66CCFF;padding-left: 5px;height: 30px;line-height: 30px;">
            游戏攻略
        </div>
        <div style="display: flex;height: 300px;margin-top: 20px;grid-gap: 10px;cursor: pointer;border: 1px solid #666;"
            v-for="item in data.introductionData" @click="navTo('/front/introductionDetail?id=' + item.id)">
            <div style="flex: 1;">
                <img :src="item.img" alt="" style="width: 100%;height: 100%;display: block;border-radius: 5%;">
            </div>
            <div style="flex: 5;">
                <div style="font-size: 20px;font-weight: bold;">{{ item.title }}</div>
                <span class="line6"
                    style="height: 70%;font-size: 16px;margin-top: 10px;line-height: 20px;text-align: justify;">{{
                        item.description }}</span>
                <div
                    style="display: flex;align-items: center;justify-content: center;margin-top: 0px;grid-gap: 5px;font-size: 16px;">
                    <span style="font-size: 16px;font-weight: bold;vertical-align: middle;height: 20px">作者:</span>
                    <div>
                        <img :src="item.userAvatar" alt=""
                            style="width: 20px;height: 20px;border-radius: 50%;vertical-align: middle;">
                        <span style="font-size: 16px;vertical-align: middle;">
                            {{ item.userName }}
                        </span>
                    </div>
                </div>
                <div style="display: flex;align-items: center;justify-content: center;color: #666;">
                    发布时间:{{ item.time }}
                </div>
            </div>
        </div>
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

const navTo = (url) => {
    location.href = url
}

</script>

<style>
.line6 {
    word-break: break-all;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 6;
    /* 超出多少行省略 */
    overflow: hidden;
}
</style>