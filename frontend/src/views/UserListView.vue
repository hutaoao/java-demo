<template>
  <div class="page-card">
    <div class="toolbar">
      <el-input
        v-model="query.username"
        placeholder="按用户名搜索"
        clearable
        style="width: 200px"
        @keyup.enter="search"
      />
      <el-select v-model="query.role" placeholder="角色" clearable style="width: 140px">
        <el-option label="管理员" value="ADMIN" />
        <el-option label="编辑" value="EDITOR" />
      </el-select>
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <div style="flex: 1"></div>
      <el-button type="primary" @click="openCreate">新建账号</el-button>
    </div>

    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="用户名" min-width="140" />
      <el-table-column prop="nickname" label="昵称" min-width="120" />
      <el-table-column label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'">
            {{ row.role === 'ADMIN' ? '管理员' : '编辑' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @current-change="load"
        @size-change="handleSizeChange"
      />
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="editing ? '编辑账号' : '新建账号'"
      width="480px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="!!editing" maxlength="32" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            :placeholder="editing ? '不修改请留空' : '至少 6 位'"
            maxlength="32"
          />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" maxlength="32" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" style="width: 100%" :disabled="isEditingSelf">
            <el-option label="编辑" value="EDITOR" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status" :disabled="isEditingSelf">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getUsers, createUser, updateUser } from '../api/user'
import { getCurrentUser } from '../api/auth'
import { useAuth, setAuth } from '../store/auth'

const { state } = useAuth()

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  role: '',
  status: ''
})
const list = ref([])
const total = ref(0)
const loading = ref(false)

const dialogVisible = ref(false)
const saving = ref(false)
const editing = ref(null)
const formRef = ref()
const form = reactive({
  username: '',
  password: '',
  nickname: '',
  role: 'EDITOR',
  status: 1
})

const isEditingSelf = computed(() => editing.value?.id === state.user?.id)

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 32, message: '用户名长度需在 4-32 之间', trigger: 'blur' }
  ],
  password: [
    {
      trigger: 'blur',
      validator: (rule, value, callback) => {
        if (!editing.value && !value) {
          callback(new Error('请输入密码'))
        } else if (value && value.length < 6) {
          callback(new Error('密码至少 6 位'))
        } else {
          callback()
        }
      }
    }
  ]
}

function buildParams() {
  const params = { pageNum: query.pageNum, pageSize: query.pageSize }
  if (query.username) params.username = query.username
  if (query.role) params.role = query.role
  if (query.status !== '' && query.status !== null && query.status !== undefined) {
    params.status = query.status
  }
  return params
}

async function load() {
  loading.value = true
  try {
    const page = await getUsers(buildParams())
    list.value = page.records
    total.value = page.total
  } catch {
    // 错误信息由 axios 拦截器提示
  } finally {
    loading.value = false
  }
}

function search() {
  query.pageNum = 1
  load()
}

function reset() {
  query.username = ''
  query.role = ''
  query.status = ''
  query.pageNum = 1
  load()
}

function handleSizeChange() {
  query.pageNum = 1
  load()
}

function openCreate() {
  editing.value = null
  form.username = ''
  form.password = ''
  form.nickname = ''
  form.role = 'EDITOR'
  form.status = 1
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = { ...row }
  form.username = row.username
  form.password = ''
  form.nickname = row.nickname || ''
  form.role = row.role
  form.status = row.status
  dialogVisible.value = true
}

async function save() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      const payload = {
        nickname: form.nickname,
        role: form.role,
        status: form.status
      }
      if (form.password) payload.password = form.password
      await updateUser(editing.value.id, payload)
      ElMessage.success('更新成功')
      if (editing.value.id === state.user?.id) {
        const me = await getCurrentUser()
        setAuth(state.token, me)
      }
    } else {
      await createUser({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        role: form.role,
        status: form.status
      })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    await load()
  } catch {
    // 错误信息由 axios 拦截器提示
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>
