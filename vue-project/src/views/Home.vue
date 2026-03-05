<template>
    <div>
        <!-- <div class="card">123456</div> -->
        <div class="card" style="margin-top: 10px;" v-if="data.user.role === 'USER'">
            <div style="font-size: 25px;font-weight: bold;margin-bottom: 20px;">系统公告</div>
            <div class="timeline-scroll-container" v-infinite-scroll="load" :infinite-scroll-disabled="disabled"
                infinite-scroll-distance="10">
                <el-timeline>
                    <el-timeline-item v-for="(item, index) in displayData" :key="item.id || index"
                        :timestamp="item.time" placement="top" color="#4daedb">
                        <h4>{{ item.title }}</h4>
                        <p>{{ item.content }}</p>
                    </el-timeline-item>
                </el-timeline>
                <p v-if="loading" class="status-text">加载中...</p>
                <p v-if="noMore && data.noticeData.length > 0" class="status-text">没有更多了</p>
                <p v-if="data.noticeData.length === 0" class="status-text empty">暂无公告</p>
            </div>
        </div>
        <div v-else >
            <div style="display: flex;grid-gap: 10px;">
                <div class="card" style="height: 400px;width: 50%;" id="pie"></div>
                <div class="card" style="height: 400px;width: 50%;" id="bar"></div>
            </div>
            <div class="card" style="height: 440px;width: 100%;margin-top: 10px;" id="line"></div>
        </div>
    </div>
</template>
<script setup>
import request from '@/utils/request';
import { ElMessage } from 'element-plus';
import { computed, ref, reactive, onMounted } from 'vue';
import * as echarts from 'echarts';

const data = reactive({
    user: JSON.parse(localStorage.getItem('code_user') || "{}"),
    noticeData: []
})

// 分页显示控制
const displayCount = ref(3)     // 默认显示3条
const pageSize = 2              // 每次加载2条
const loading = ref(false)      // 加载状态

// 计算当前显示的数据（关键！）
const displayData = computed(() => {
    return data.noticeData.slice(0, displayCount.value)
})

// 是否还有更多数据
const noMore = computed(() => {
    return displayCount.value >= data.noticeData.length
})

// 是否禁用滚动加载
const disabled = computed(() => {
    return loading.value || noMore.value || data.noticeData.length === 0
})

// 加载所有公告数据
const loadNotice = () => {
    request.get('/notice/selectAll').then(res => {
        if (res.code === '200') {
            data.noticeData = res.data || []
            // 初始只显示3条（通过displayData计算属性自动处理）
        } else {
            ElMessage.error(res.msg)
        }
    })
}

// 无限滚动加载更多
const load = () => {
    if (loading.value || noMore.value) return

    loading.value = true

    setTimeout(() => {
        displayCount.value += pageSize

        // 确保不超过总数
        if (displayCount.value > data.noticeData.length) {
            displayCount.value = data.noticeData.length
        }

        loading.value = false
    }, 500)
}
// const loadNotice = () => {
//     request.get('/notice/selectAll').then(res => {
//         if (res.code === '200') {
//             data.noticeData = res.data
//         } else {
//             ElMessage.error(res.msg)
//         }
//     })
// }

loadNotice()

// 绘制饼状图
const loadPie = () => {
    request.get('/echarts/pie').then(res => {
        if (res.code === '200') {
            let chartDom = document.getElementById('pie');
            let myChart = echarts.init(chartDom);
            pieOptions.series[0].data = res.data
            myChart.setOption(pieOptions);
        }
    })
}


let pieOptions = {
    title: {
        text: '不同用户发布攻略数量饼状图',
        subtext: '统计维度:用户名称',
        left: 'center'
    },
    tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b} : {c} ({d}%)'
    },
    legend: {
        orient: 'vertical',
        left: 'left'
    },
    series: [
        {
            name: '数量占比',
            type: 'pie',
            radius: '50%',
            data: [
                { value: 1048, name: 'Search Engine' },
                { value: 735, name: 'Direct' },
                { value: 580, name: 'Email' },
                { value: 484, name: 'Union Ads' },
                { value: 300, name: 'Video Ads' }
            ],

        }
    ]
};

// 绘制柱状图
const loadbar = () => {
    request.get('/echarts/bar').then(res => {
        if (res.code === '200') {
            let chartDom = document.getElementById('bar');
            let myChart = echarts.init(chartDom);
            barOptions.xAxis.data = res.data.xAxis
            barOptions.series[0].data = res.data.yAxis
            myChart.setOption(barOptions);
        }
    })

}
onMounted(() => {
    loadPie()
    loadbar()
})

let barOptions = {
    title: {
        text: '不同用户发布攻略数量Top5',//主标题
        subtext: '统计维度:攻略分类',//副标题
        left: 'center'
    },
    grid: {
        //设置底部距离
        // top: '10%',
        bottom: '10%'
    },
    legend: {
        orient: 'vertical',
        left: 'left'
    },
    xAxis: {
        type: 'category',
        data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
        name: '攻略分类',
        axisLabel: {
            show: true,
            interval: 0,
            rotate: -60,
            inside: false,
            margin: 6,
        }
    },
    yAxis: {
        type: 'value',
        name: '攻略数量'
    },
    tooltip: {
        trigger: 'item',
    },
    series: [
        {
            data: [120, 200, 150, 80, 70, 110, 130],
            type: 'bar'
        }
    ]

}

// 绘制折线图
const loadline = () => {
    request.get('/echarts/line').then(res => {
        if (res.code === '200') {
            let chartDom = document.getElementById('line');
            let myChart = echarts.init(chartDom);
            lineOptions.xAxis.data = res.data.xAxis
            lineOptions.series[0].data = res.data.yAxis
            myChart.setOption(lineOptions);
        }
    })

}

let lineOptions = {
    title: {
        text: '最近一周攻略发布量',//主标题
        subtext: '统计维度:最近一周',//副标题
        left: 'center'
    },
    grid: {
        left: '3%',
        right: '4%',
        top:'25%',
        bottom:'5%',
        containLabel: true
    },
    legend: {
        data: [],
        template: ""
    },
    xAxis: {
        type: 'category',
        data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
        name: '日期',
    },
    yAxis: {
        type: 'value',
        name: '攻略数量'
    },
    tooltip: {
        trigger: 'item',
    },
    series: [
        {
            name: '攻略数量',
            data: [120, 200, 150, 80, 70, 110, 130],
            type: 'line',
            smooth: true,
            markLine: {
                data: [{ type: 'average', name: '最近一周攻略发布数量平均数' }]
            },
            markPoint: {
                data: [
                    { type: 'max', name: '最大值' },
                    { type: 'min', name: '最小值' },
                ]
            }
        }
    ]

}
onMounted(() => {
    loadPie()
    loadbar()
    loadline()
})

</script>

<style>
.timeline-scroll-container {
    max-height: 400px;
    /* 固定高度，超出才滚动 */
    overflow-y: auto;
    /* 垂直滚动 */
    padding-right: 10px;
}

/* 自定义滚动条 */
.timeline-scroll-container::-webkit-scrollbar {
    width: 6px;
}

.timeline-scroll-container::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
}

.timeline-scroll-container::-webkit-scrollbar-thumb {
    background: #c0c4cc;
    border-radius: 3px;
}

.timeline-scroll-container::-webkit-scrollbar-thumb:hover {
    background: #909399;
}

/* 时间线样式 */
:deep(.el-timeline) {
    padding-left: 0;
}

:deep(.el-timeline-item__node) {
    background-color: #4daedb !important;
}

h4 {
    margin: 0 0 8px 0;
    color: #303133;
    font-size: 16px;
    font-weight: 600;
}

p {
    margin: 0;
    color: #606266;
    font-size: 14px;
    line-height: 1.6;
}

.status-text {
    text-align: center;
    padding: 15px;
    color: #909399;
    font-size: 14px;
}

.empty {
    color: #c0c4cc;
}
</style>