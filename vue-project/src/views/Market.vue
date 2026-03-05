<template>
    <div>
        <div class="card" style="margin-bottom: 5px;">
            <el-input clearable @clear="load" style="width: 260px;margin-right: 5px;" v-model="data.name"
                placeholder="请输入标题查询" prefix-icon="Search"></el-input>
            <el-button type="info" @click="load">查询</el-button>
            <el-button @click="reset" style="margin: 0;">重置</el-button>
        </div>

        <div class="card" style="margin-bottom: 5px;" v-if="data.user.role === 'ADMIN'">
            <el-button type="info" @click="handleAdd">新增</el-button>
        </div>

        <div class="card" style="margin-bottom: 5px;">
            <el-table :data="data.tableData" style="width: 100%"
                :header-cell-style="{ color: '#333', backgroundColor: '#eaf4ff' }">
                <el-table-column prop="img" label="物品图片" width="150">
                    <template #default="scope">
                        <el-image v-if="scope.row.img" :src="scope.row.img" :preview-src-list="[scope.row.img]"
                            style="width: 40px;height: 40px;border-radius: 5px;display: block;"
                            :preview-teleported=true />
                    </template>
                </el-table-column>
                <el-table-column prop="name" label="物品名称" width="200" />
                <el-table-column prop="price" label="物品价格" />
                <el-table-column prop="num" label="剩余数量" />
                <el-table-column label="操作" width="100">
                    <template #default="scope" v-if="data.user.role === 'ADMIN'">
                        <el-button type="primary" icon="Edit" circle @click="handleEdit(scope.row)"></el-button>
                        <el-button type="danger" icon="Delete" circle @click="del(scope.row.id)"></el-button>
                    </template>
                    <template #default="scope" v-else>
                        <el-button type="info"  @click="buy(scope.row)">购买</el-button>
                    </template>
                </el-table-column>
            </el-table>
        </div>

        <div class="card">
            <el-pagination v-model:current-page="data.pageNum" v-model:page-size="data.pageSize"
                layout="total, sizes, prev, pager, next, jumper" :page-sizes="[5, 10, 20, 50]" :total="data.total"
                @current-change="load" @size-change="load" />
        </div>

        <el-dialog v-model="data.formVisible" title="物品信息" width="500" destroy-on-close>
            <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px"
                style="padding: 20px 30px 10px 0;">
                <el-form-item label="物品名称" prop="name">
                    <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入物品名称" />
                </el-form-item>
                <el-form-item label="物品价格" prop="price">
                    <el-input v-model="data.form.price" autocomplete="off" placeholder="请输入物品价格" />
                </el-form-item>
                <el-form-item label="剩余数量" prop="num">
                    <el-input v-model="data.form.num" autocomplete="off" placeholder="请输入剩余数量" />
                </el-form-item>
                <el-form-item label="物品图片" prop="img">
                    <el-upload action="http://localhost:9999/files/upload" :headers="{ token: data.user.token }"
                        :on-success="handleFileSuccess" list-type="picture">
                        <el-button type="info">上传图片</el-button>
                    </el-upload>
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
    name: null,
    pageNum: 1,
    pageSize: 5,
    total: 3,
    tableData: [],
    form: {},
    formVisible: false,
    rules: {
        name: [{ required: true, message: "请填写名称", trigger: 'blur' }],
        price: [{ required: true, message: "请填写价格", trigger: 'blur' }],
        num: [{ required: true, message: "请输入物品数量", trigger: 'blur' }],
    }
})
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


const handleAdd = () => {
    data.formVisible = true
    data.form = {}
}

const handleEdit = (row) => {
    data.form = JSON.parse(JSON.stringify(row))
    data.formVisible = true
}

const add = () => {
    request.post('/market/add', data.form).then(res => {
        if (res.code === '200') {
            ElMessage.success("新增成功")
            data.formVisible = false
            load()
        } else {
            ElMessage.error(res.msg)
        }
    })
}

const update = () => {
    request.post('/market/update', data.form).then(res => {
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
            data.form.id ? update() : add()
        }
    })
}

const del = (id) => {
    ElMessageBox.confirm("数据删除后无法恢复，确认要删除吗？", '删除确认', { type: 'warning' }).then(res => {
        request.delete('/market/delete/' + id).then(res => {
            if (res.code === '200') {
                ElMessage.success('删除成功')
                load()
            } else {
                ElMessage.error(res.msg)
            }
        })
    }).catch(err => { })
}

const handleFileSuccess = (res) => {
    data.form.img = res.data
}

const buy = (row) =>{
    request.post('/shopping/add',{
        userId: data.user.id,
        marketId: row.id,
    }).then(res => {
        if(res.code === '200'){
            ElMessage.success('添加成功')
            load()
        }else{
            ElMessage.error(res.msg)
        }
    })
}

</script>