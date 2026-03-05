<template>
  <div>
    <div class="card" style="margin-bottom: 5px;white-space: nowrap;overflow: hidden;">
      <el-input clearable @clear="load" style="width: 260px;margin-right: 5px;" v-model="data.name"
        placeholder="请输入名称查询" :prefix-icon="Search"></el-input>
      <el-button type="info" @click="load">查询</el-button>
      <el-button @click="reset" style="margin: 0;">重置</el-button>
      <el-input clearable @clear="load" style="width: 260px;margin-right: 5px;margin-left: 10px;"
        v-model="data.username" placeholder="请输入账号查询" :prefix-icon="Search"></el-input>
      <el-button type="info" @click="load">查询</el-button>
      <el-button @click="reset" style="margin: 0;">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px;white-space: nowrap;overflow: hidden;">
      <el-button type="info" @click="handleAdd">新增</el-button>
      <el-button type="danger" @click="deleteBatch">批量删除</el-button>
      <el-button type="success" @click="exportData">批量导出</el-button>
      <el-upload 
        style="display: inline-block;margin-left: 10px;" 
        action="http://localhost:9999/user/import"
        :headers="{ token: data.user.token || '' }"
        :show-file-list="false" 
        :on-success="handleImportSuccess"
        :on-error="handleImportError">
        <el-button type="primary">批量导入</el-button>
      </el-upload>
    </div>
    <div class="card" style="margin-bottom: 5px;">
      <el-table :data="data.tableData" style="width: 100%" @selection-change="handleSelectionChange"
        :header-cell-style="{ color: '#333', backgroundColor: '#eaf4ff' }">
        <el-table-column type="selection" />
        <el-table-column prop="username" label="头像" width="150" >
          <template #default="scope">
            <el-image v-if="scope.row.avatar" :src="scope.row.avatar" :preview-src-list="[scope.row.avatar]" style="width: 40px;height: 40px;border-radius: 50%;display: block;" :preview-teleported = true />
          </template>
        </el-table-column>
        <el-table-column prop="username" label="账号" width="150" />
        <el-table-column prop="name" label="名称" width="200" />
        <el-table-column prop="phone" label="电话" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column label="操作" width="100">
          <template #default="scope">
            <el-button type="primary" icon="Edit" circle @click="handleEdit(scope.row)"></el-button>
            <el-button type="danger" icon="Delete" circle @click="del(scope.row.id)"></el-button>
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
    <el-dialog v-model="data.FormVisible"  title="管理员信息" width="500" destroy-on-close>
      <el-form ref="fromRef" :model="data.form" :rules="data.rules" label-width="80px"
        style="padding: 20px 30px 10px 0;">
        
        <el-form-item label="账号" prop="username">
          <el-input v-model="data.form.username" autocomplete="off" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入名称"/>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="data.form.phone" autocomplete="off" placeholder="请输入电话"/>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="data.form.email" autocomplete="off" placeholder="请输入邮箱"/>
        </el-form-item>
        <el-form-item label="头像" prop="avatar">
          <el-upload 
          action="http://localhost:9999/files/upload"
          :headers="{token:data.user.token}"
          :on-success="handleFileSuccess"
          list-type="picture"
          >
          <el-button type="info">上传头像</el-button>
        </el-upload>
        </el-form-item>

      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.FormVisible = false">取消</el-button>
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
import { Search } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { reactive, ref } from 'vue'

const data = reactive({
  user: JSON.parse(localStorage.getItem('code_user') || '{}'),
  name: null,
  pageNum: 1,
  pageSize: 5,
  total: 3,
  username: null,
  tableData: [],
  FormVisible: false,
  form: {},
  rules: {
    username: [{ required: true, message: "请填写账号", trigger: 'blur' }],
    name: [{ required: true, message: "请填写名称", trigger: 'blur' }],
    phone: [{ required: true, message: "请填写手机号", trigger: 'blur' }],
    email: [{ required: true, message: "请填写邮箱", trigger: 'blur' }]
  },
  rows: [],
  ids: []
})

const fromRef = ref()

const load = () => {
  request.get('/admin/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      username: data.username
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list
      data.total = res.data.total
    } else {
      ElMessage.error(res.msg)
    }
  })
}

load()

const reset = () => {
  data.name = null
  data.username = null
  load()
}

const handleAdd = () => {
  data.FormVisible = true
  data.form = {}
}

const add = () => {
  fromRef.value.validate((valid) => {
    if (valid) {
      request.post('/admin/add', data.form).then(res => {
        if (res.code === '200') {
          data.FormVisible = false
          ElMessage.success('新增成功')
          load()
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}

const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.FormVisible = true
}

const update = () => {
  fromRef.value.validate((valid) => {
    if (valid) {
      request.put('/admin/update', data.form).then(res => {
        if (res.code === '200') {
          data.FormVisible = false
          ElMessage.success('修改成功')
          load()
        } else {
          ElMessage.error(res.msg)
        }
      })
    }
  })
}

const del = (id) => {
  ElMessageBox.confirm("数据删除后无法恢复，确认要删除吗？", '删除确认', { type: 'warning' }).then(res => {
    request.delete('/admin/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => { })
}

const handleSelectionChange = (rows) => {
  data.rows = rows
  data.ids = data.rows.map(v => v.id)
}

const deleteBatch = () => {
  if (data.rows.length === 0) {
    ElMessage.warning('请选择数据')
    return
  }
  ElMessageBox.confirm("数据删除后无法恢复，确认要删除吗？", '删除确认', { type: 'warning' }).then(res => {
    request.delete('/admin/deleteBatch', { data: data.rows }).then(res => {
      if (res.code === '200') {
        ElMessage.success('批量删除成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => { })
}

const save = () => {
  data.form.id ? update() : add()
}

const exportData = () => {
  let idsStr = data.ids.join(",")//将数组转换成字符串
  let url = `http://localhost:9999/admin/export?username=${data.username === null ? '' : data.username}`
    + `&name=${data.name === null ? '' : data.name}`
    + `&ids=${idsStr}`
    + `&token=${data.user.token}`
  window.open(url)
}

const handleImportSuccess = (res) => {
  if(res.code === '200'){
    ElMessage.success("批量导入成功")
    load()
  } else{
    ElMessage.error(res.msg)
  }
}
const handleImportError = () => {
  ElMessage.error(res.msg)
}

const handleFileSuccess = (res) =>{
  data.form.avatar = res.data
}
</script>