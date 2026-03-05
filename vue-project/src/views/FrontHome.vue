<template>
    <div style="min-width: 960px;">
        <el-container>
            <el-header height="300px">
                <div style="width: 90%;margin: 20px  auto;">
                    <el-carousel :interval="5000" arrow="always">
                        <el-carousel-item v-for="item in data.imgList" :key="item.id">
                            <img :src="item.idView" style="width: 100%; height: 100%;">
                        </el-carousel-item>
                    </el-carousel>
                </div>
            </el-header>
            <el-main>
                <div style="width: 90%;margin: 20px auto;">
                    <div
                        style="font-size: 20px;font-weight: bold;margin-bottom: 20px;border-left: 5px solid #66CCFF;padding-left: 5px;height: 30px;line-height: 30px;">
                        游戏攻略
                    </div>
                    <div style="display: flex;height: 300px;margin-bottom: 20px;grid-gap: 10px;cursor: pointer;border: 1px solid #666;"
                        v-for="item in data.introductionData" @click="navTo('/front/introductionDetail?id=' + item.id)">
                        <div style="flex: 1;">
                            <img :src="item.img" alt=""
                                style="width: 100%;height: 100%;display: block;border-radius: 5%;">
                        </div>
                        <div style="flex: 5;">
                            <div style="font-size: 20px;font-weight: bold;">{{ item.title }}</div>
                            <span class="line6"
                                style="height: 70%;font-size: 16px;margin-top: 10px;line-height: 20px;text-align: justify;">{{
                                    item.description }}</span>
                            <div
                                style="display: flex;align-items: center;justify-content: center;margin-top: 0px;grid-gap: 5px;font-size: 16px;">
                                <span
                                    style="font-size: 16px;font-weight: bold;vertical-align: middle;height: 20px">作者:</span>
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

                <div style="width: 90%;margin: 20px auto;">
                    <div
                        style="font-size: 20px;font-weight: bold;margin-bottom: 20px;border-left: 5px solid #66CCFF;padding-left: 5px;height: 30px;line-height: 30px;">
                        神韵商城
                    </div>
                    <div style="width: 80%; margin: 0 auto;">
                        <div style="margin-bottom: 5px;">
                            <el-input clearable @clear="load" style="width: 260px;margin-right: 5px;"
                                v-model="data.name" placeholder="请输入标题查询" prefix-icon="Search"></el-input>
                            <el-button type="info" @click="load">查询</el-button>
                            <el-button @click="reset" style="margin: 0;">重置</el-button>
                        </div>

                        <div style="margin-bottom: 5px;background-color: #f2f4ff;">
                            <el-table :data="data.tableData" style="width: 100%" max-height="400px"
                                :header-cell-style="{ color: '#333', backgroundColor: '#f2f4ff' }"
                                :cell-style="{ backgroundColor: '#f2f4ff' }">
                                <el-table-column prop="name" label="物品名称" width="600" />
                                <el-table-column prop="price" label="物品价格" width="400" />
                                <el-table-column prop="num" label="剩余数量" width="337" />
                            </el-table>
                        </div>
                    </div>
                </div>

            </el-main>
            <el-footer height="30px" style="background-color: #e5e7f3;width: 90%;margin: auto;">
                <div>
                    <div style="text-align: center;">Copyright©6666 HUAJI
                        <a href="" style="color: inherit;text-decoration: inherit;">京ICP备没有号</a>
                        &nbsp;&nbsp;|&nbsp;&nbsp;京ICP证没有号
                    </div>
                </div>
            </el-footer>
        </el-container>
    </div>
</template>
<script setup>
import request from '@/utils/request';
import { reactive, ref } from 'vue';
import { ElMessage } from 'element-plus';

const data = reactive({
    user: JSON.parse(localStorage.getItem('code_user') || "{}"),
    name: null,
    pageNum: 1,
    pageSize: 5,
    total: 3,
    tableData: [],
    form: {},
    formVisible: false,
    introductionData: [],
    imgList:[
        { id: 0, idView: new URL('@/assets/img/1.png', import.meta.url).href },
        { id: 1, idView: new URL('@/assets/img/2.jpg', import.meta.url).href },
        { id: 2, idView: new URL('@/assets/img/3.png', import.meta.url).href },
    ]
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

const formRef = ref()

const load = () => {
    request.get('/market/selectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            name: data.name,
        }
    }).then(res => {
        if (res.code === '200') {
            data.tableData = res.data?.list
            data.total = res.data?.total
        } else {
            ElMessage.error(res.msg)
        }
    })
}
load()

// 修正：添加重置方法
const reset = () => {
    data.name = null
    load()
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

.el-carousel__item h3 {
    color: #475669;
    opacity: 0.75;
    line-height: 300px;
    margin: 0;
    text-align: center;
}

.el-carousel__item:nth-child(2n) {
    background-color: #99a9bf;
}

.el-carousel__item:nth-child(2n + 1) {
    background-color: #d3dce6;
}
</style>