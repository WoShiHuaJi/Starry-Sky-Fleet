<template>
    <div>
        <div class="card" style="margin-bottom: 5px;">
            <el-input clearable @clear="load" style="width: 260px;margin-right: 5px;" v-model="data.userName"
                placeholder="请输入用户名查询" prefix-icon="Search"></el-input>
            <el-button type="info" @click="load">查询</el-button>
            <el-button @click="reset" style="margin: 0;">重置</el-button>
        </div>

        <div class="card" style="margin-bottom: 5px;">
            <el-table :data="data.tableData" style="width: 100%"
                :header-cell-style="{ color: '#333', backgroundColor: '#eaf4ff' }">
                <el-table-column prop="marketImg" label="物品图片" width="150">
                    <template #default="scope">
                        <el-image v-if="scope.row.marketImg" :src="scope.row.marketImg"
                            :preview-src-list="[scope.row.marketImg]"
                            style="width: 40px;height: 40px;border-radius: 5px;display: block;"
                            :preview-teleported=true />
                    </template>
                </el-table-column>
                <el-table-column prop="marketName" label="物品名称" width="200" />
                <el-table-column prop="userName" label="用户名" />
                <el-table-column prop="time" label="订单时间" />
                <el-table-column prop="status" label="审核状态">
                    <template v-slot="scope">
                        <el-tag type="warning" v-if="scope.row.status === '待处理'">{{ scope.row.status }}</el-tag>
                        <el-tag type="success" v-if="scope.row.status === '已通过'">{{ scope.row.status }}</el-tag>
                        <el-tag type="danger" v-if="scope.row.status === '被驳回'">{{ scope.row.status }}</el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="reason" label="审核说明" />
                <el-table-column label="操作" width="200" v-if="data.user.role === 'ADMIN'">
                    <template #default="scope">
                        <el-button :disabled="scope.row.status !== '待处理'" type="info"
                            @click="handleEdit(scope.row)">审核</el-button>
                    </template>
                </el-table-column>
            </el-table>
        </div>

        <div class="card">
            <el-pagination v-model:current-page="data.pageNum" v-model:page-size="data.pageSize"
                layout="total, sizes, prev, pager, next, jumper" :page-sizes="[5, 10, 20, 50]" :total="data.total"
                @current-change="load" @size-change="load" />
        </div>

        <el-dialog v-model="data.formVisible" title="订单审核" width="60%" destroy-on-close>
            <el-form ref="formRef" :model="data.form" label-width="80px" style="padding: 20px 30px 10px 0;">
                <el-form-item label="审核状态" prop="status" v-if="data.user.role === 'ADMIN'">
                    <el-radio-group v-model="data.form.status">
                        <el-radio-button label="已通过" value="已通过" />
                        <el-radio-button label="被驳回" value="被驳回" />
                    </el-radio-group>
                </el-form-item>
                <el-form-item label="审核说明" prop="reason"
                    v-if="data.user.role === 'ADMIN' && data.form.status === '被驳回'">
                    <el-input v-model="data.form.reason" autocomplete="off" placeholder="请输入审核说明" />
                </el-form-item>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="data.formVisible = false">取消</el-button>
                    <el-button type="primary" @click="save">
                        保存
                    </el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>
<script setup>
import request from '@/utils/request';
import { ElMessage, ElMessageBox } from 'element-plus';
import { reactive, ref } from 'vue';

const formRef = ref()

const data = reactive({
    user: JSON.parse(localStorage.getItem('code_user') || "{}"),
    userName: null,
    pageNum: 1,
    pageSize: 5,
    total: 3,
    tableData: [],
    form: {},
    formVisible: false,
})
const load = () => {
    request.get('/shopping/selectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            userName: data.userName,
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
    data.userName = null
    load()
}

const handleEdit = (row) => {
    data.form = JSON.parse(JSON.stringify(row))
    data.formVisible = true
}


const update = () => {
    request.post('/shopping/update', data.form).then(res => {
        if (res.code === '200') {
            ElMessage.success("更新成功")
            data.formVisible = false
            load()
        } else {
            ElMessage.error(res.msg)
        }
    })
}

const save = () => {
    formRef.value.validate(valid => {
        if (valid) {
            update()
        }
    })
}

</script>