<template>
    <div>
        <div class="card" style="margin-bottom: 5px;">
            <el-input clearable @clear="load" style="width: 260px;margin-right: 5px;" v-model="data.title"
                placeholder="请输入标题查询" prefix-icon="Search"></el-input>
            <el-button type="info" @click="load">查询</el-button>
            <el-button @click="reset" style="margin: 0;">重置</el-button>
        </div>

        <div class="card" style="margin-bottom: 5px;" v-if="data.user.role === 'USER'">
            <el-button type="info" @click="handleAdd">提交申请</el-button>
        </div>

        <div class="card" style="margin-bottom: 5px;">
            <el-table :data="data.tableData" style="width: 100%"
                :header-cell-style="{ color: '#333', backgroundColor: '#eaf4ff' }">
                <el-table-column prop="title" label="标题" />
                <el-table-column prop="userName" label="发布用户" width="100" />
                <el-table-column prop="content" label="订单内容" width="150">
                    <template v-slot="scope">
                        <el-button type="primary" @click="viewContent(scope.row.content)">点击查看</el-button>
                    </template>
                </el-table-column>
                <el-table-column prop="time" label="发布时间" />
                <el-table-column prop="status" label="审核状态">
                    <template v-slot="scope">
                        <el-tag type="warning" v-if="scope.row.status === '待审核'">{{ scope.row.status }}</el-tag>
                        <el-tag type="success" v-if="scope.row.status === '已通过'">{{ scope.row.status }}</el-tag>
                        <el-tag type="danger" v-if="scope.row.status === '被驳回'">{{ scope.row.status }}</el-tag>
                    </template>
                </el-table-column>

                <el-table-column prop="reason" label="审核说明" />
                <el-table-column label="操作" width="100">
                    <template #default="scope" v-if="data.user.role === 'USER'">
                        <el-button :disabled="scope.row.status !== '待审核'" type="primary" icon="Edit" circle
                            @click="handleEdit(scope.row)"></el-button>
                        <el-button :disabled="scope.row.status !== '待审核'" type="danger" icon="Delete" circle
                            @click="del(scope.row.id)"></el-button>
                    </template>
                    <template #default="scope" v-if="data.user.role === 'ADMIN'">
                        <el-button :disabled="scope.row.status !== '待审核'" type="info"
                            @click="handleEdit(scope.row)">审核</el-button>
                    </template>
                </el-table-column>
            </el-table>
        </div>

        <div class="card">
            <el-pagination v-model:current-page="data.pageNum" v-model:page-size="data.pageSize"
                layout="total, sizes, prev, pager, next, jumper" :page-sizes="[5, 10, 20, 50]" :total="data.total"
                @current-change="load" @size-change="load" />
            <!-- 还有两个涉及后期数据交互，暂时不写
         @size-change="handleSizeChange"
        @current-change="handleCurrentChange" -->
        </div>

        <el-dialog v-model="data.viewVisible" title="攻略信息" width="60%" destroy-on-close>
            <div v-html="data.content" style="padding: 0 20px;"></div>
        </el-dialog>

        <el-dialog v-model="data.formVisible" title="订单申请" width="60%" destroy-on-close>
            <el-form ref="formRef" :model="data.form" label-width="80px" style="padding: 20px 30px 10px 0;"
                :rules="data.rules">
                <el-form-item label="订单标题" prop="title" v-if="data.user.role === 'USER'">
                    <el-input v-model="data.form.title" autocomplete="off" placeholder="请输入标题并备注WTS 或 WTB" />
                </el-form-item>
                <el-form-item label="订单信息" prop="content" v-if="data.user.role === 'USER'">
                    <div style="border: 1px solid #ccc ;width: 100%;">
                        <Toolbar style="border-bottom: 1px solid #ccc" :editor="editorRef"
                            :defaultConfig="toolbarConfig" :mode="mode" />
                        <Editor style="height: 500px; overflow-y: hidden;" v-model="data.form.content"
                            :defaultConfig="editorConfig" :mode="mode" @onCreated="handleCreated" />
                    </div>
                </el-form-item>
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
import { ElMessage, ElMessageBox } from 'element-plus';
import request from '@/utils/request';
import { onBeforeUnmount, ref, shallowRef, onMounted, reactive } from 'vue';
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import '@wangeditor/editor/dist/css/style.css'

const formRef = ref()

const data = reactive({
    user: JSON.parse(localStorage.getItem('code_user') || "{}"),
    title: null,
    pageNum: 1,
    pageSize: 5,
    total: 3,
    tableData: [],
    form: {},
    formVisible: false,
    content: null,
    viewVisible: false,
    categoryData: [],
    rules: {
        title: [{ required: true, message: "标题不能为空", trigger: 'blur' }],
    }
})

const load = () => {
    request.get('/apply/selectPage', {
        params: {
            pageNum: data.pageNum,
            pageSize: data.pageSize,
            title: data.title,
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
    data.title = null
    load()
}


const handleAdd = () => {
    data.formVisible = true
    data.form = {}
    data.form.userId = data.user.id
}

const handleEdit = (row) => {
    data.form = JSON.parse(JSON.stringify(row))
    data.formVisible = true
}

const add = () => {
    request.post('/apply/add', data.form).then(res => {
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
    request.post('/apply/update', data.form).then(res => {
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

const viewContent = (content) => {
    data.content = content
    data.viewVisible = true
}

const del = (id) => {
    ElMessageBox.confirm("数据删除后无法恢复，确认要删除吗？", '删除确认', { type: 'warning' }).then(res => {
        request.delete('/apply/delete/' + id).then(res => {
            if (res.code === '200') {
                ElMessage.success('删除成功')
                load()
            } else {
                ElMessage.error(res.msg)
            }
        })
    }).catch(err => { })
}

/* wangEditor5 初始化开始 */
const editorRef = shallowRef()//编辑器实例，必须用 shallowRef
const mode = 'default'
const editorConfig = { MENU_CONF: {} }
//图片上传配置
// editorConfig.MENU_CONF['uploadImage'] = {
//     headers: {
//         token: data.user.token,
//     },
//     server: 'http://localhost:9999/files/wang/upload',// 服务端图片上传接口
//     fieldName: 'file' //服务端图片上传接口参数
// }
//组件销毁时，也及时销毁编辑器，否则可能会造成内存泄漏
onBeforeUnmount(() => {
    const editor = editorRef.value
    if (editor == null) return
    editor.destroy()
})
//  记录editor实例，重要!
const handleCreated = (editor) => {
    editorRef.value = editor
}
/* wangEditor5 初始化结束 */

</script>