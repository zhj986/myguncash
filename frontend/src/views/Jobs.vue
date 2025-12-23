<template>
  <div>
    <h2>项目管理</h2>
    <el-button type="primary" @click="showDialog = true">新增项目</el-button>
    
    <el-table :data="jobs" style="margin-top: 20px">
      <el-table-column prop="name" label="项目名称"></el-table-column>
      <el-table-column prop="code" label="项目代码" width="120"></el-table-column>
      <el-table-column prop="description" label="描述"></el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" @click="editJob(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteJob(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="项目" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="项目名称">
          <el-input v-model="form.name"></el-input>
        </el-form-item>
        <el-form-item label="项目代码">
          <el-input v-model="form.code"></el-input>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveJob">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'Jobs',
  setup() {
    const jobs = ref([])
    const showDialog = ref(false)
    const form = ref({
      id: null,
      name: '',
      code: '',
      description: '',
      isActive: true
    })

    const loadJobs = async () => {
      try {
        const response = await api.get('/jobs')
        jobs.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载失败')
        jobs.value = []
      }
    }

    const saveJob = async () => {
      try {
        if (form.value.id) {
          await api.put(`/jobs/${form.value.id}`, form.value)
        } else {
          await api.post('/jobs', form.value)
        }
        showDialog.value = false
        loadJobs()
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    const editJob = (row) => {
      form.value = { ...row }
      showDialog.value = true
    }

    const deleteJob = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除吗？', '提示', {
          type: 'warning'
        })
        await api.delete(`/jobs/${id}`)
        loadJobs()
        ElMessage.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    onMounted(() => {
      loadJobs()
    })

    return {
      jobs,
      showDialog,
      form,
      saveJob,
      editJob,
      deleteJob
    }
  }
}
</script>

