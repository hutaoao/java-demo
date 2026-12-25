<template>
  <div class="page-card">
    <div class="toolbar">
      <el-input
        v-model="query.title"
        placeholder="按标题搜索"
        clearable
        style="width: 220px"
        @keyup.enter="search"
      />
      <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px">
        <el-option label="草稿" :value="0" />
        <el-option label="已发布" :value="1" />
      </el-select>
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="reset">重置</el-button>
      <div style="flex: 1"></div>
      <el-button type="primary" @click="openCreate">新增文章</el-button>
    </div>

    <el-table v-loading="loading" :data="list" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">
            {{ row.status === 1 ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="authorId" label="作者 ID" width="90" />
      <el-table-column prop="version" label="版本" width="80" />
      <el-table-column prop="createTime" label="创建时间" min-width="170" />
      <el-table-column label="操作" width="230" fixed="right">
        <template #default="{ row }">
          <template v-if="canEdit(row)">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="row.status !== 1" link type="success" @click="publish(row)">发布</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
          <el-tag v-else size="small" type="info">仅作者/管理员可操作</el-tag>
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
      :title="editing ? '编辑文章' : '新增文章'"
      width="620px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="正文" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="8" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">草稿</el-radio>
            <el-radio :value="1">已发布</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" maxlength="255" />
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
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getArticles,
  createArticle,
  updateArticle,
  deleteArticle,
  publishArticle
} from '../api/article'
import { useAuth } from '../store/auth'

const { state, isAdmin } = useAuth()

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  title: '',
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
  title: '',
  content: '',
  status: 0,
  remark: ''
})
const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }]
}

function canEdit(row) {
  return isAdmin.value || row.authorId === state.user?.id
}

function buildParams() {
  const params = { pageNum: query.pageNum, pageSize: query.pageSize }
  if (query.title) params.title = query.title
  if (query.status !== '' && query.status !== null && query.status !== undefined) {
    params.status = query.status
  }
  return params
}

async function load() {
  loading.value = true
  try {
    const page = await getArticles(buildParams())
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
  query.title = ''
  query.status = ''
  query.pageNum = 1
  load()
}

function handleSizeChange() {
  query.pageNum = 1
  load()
}

function resetForm() {
  form.title = ''
  form.content = ''
  form.status = 0
  form.remark = ''
}

function openCreate() {
  editing.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row) {
  editing.value = { ...row }
  form.title = row.title
  form.content = row.content || ''
  form.status = row.status
  form.remark = row.remark || ''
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
      await updateArticle(editing.value.id, { ...form, version: editing.value.version })
      ElMessage.success('更新成功')
    } else {
      await createArticle({ ...form })
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    await load()
  } catch (err) {
    if (err?.code === 3002) {
      dialogVisible.value = false
      await load()
    }
  } finally {
    saving.value = false
  }
}

async function publish(row) {
  try {
    await ElMessageBox.confirm(`确定发布「${row.title}」吗？`, '发布文章', { type: 'warning' })
  } catch {
    return
  }
  try {
    await publishArticle(row.id)
    ElMessage.success('发布成功')
    await load()
  } catch {
    // 拦截器已提示
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除「${row.title}」吗？`, '删除文章', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteArticle(row.id)
    ElMessage.success('删除成功')
    if (list.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1
    }
    await load()
  } catch {
    // 拦截器已提示
  }
}

onMounted(load)
</script>
