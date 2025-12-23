<template>
  <div>
    <h2>员工管理</h2>
    <el-button type="primary" @click="showDialog = true">新增员工</el-button>
    
    <el-table :data="employees" style="margin-top: 20px">
      <el-table-column prop="name" label="员工姓名"></el-table-column>
      <el-table-column prop="code" label="员工编号" width="120"></el-table-column>
      <el-table-column prop="phone" label="电话" width="150"></el-table-column>
      <el-table-column prop="email" label="邮箱"></el-table-column>
      <el-table-column prop="department" label="部门" width="120"></el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" @click="editEmployee(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteEmployee(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="员工" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="员工姓名">
          <el-input v-model="form.name"></el-input>
        </el-form-item>
        <el-form-item label="员工编号">
          <el-input v-model="form.code"></el-input>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone"></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email"></el-input>
        </el-form-item>
        <el-form-item label="部门">
          <el-input v-model="form.department"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveEmployee">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'Employees',
  setup() {
    const employees = ref([])
    const showDialog = ref(false)
    const form = ref({
      id: null,
      name: '',
      code: '',
      phone: '',
      email: '',
      department: '',
      isActive: true
    })

    const loadEmployees = async () => {
      try {
        const response = await api.get('/employees')
        employees.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载失败')
        employees.value = []
      }
    }

    const saveEmployee = async () => {
      try {
        if (form.value.id) {
          await api.put(`/employees/${form.value.id}`, form.value)
        } else {
          await api.post('/employees', form.value)
        }
        showDialog.value = false
        loadEmployees()
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    const editEmployee = (row) => {
      form.value = { ...row }
      showDialog.value = true
    }

    const deleteEmployee = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除吗？', '提示', {
          type: 'warning'
        })
        await api.delete(`/employees/${id}`)
        loadEmployees()
        ElMessage.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    onMounted(() => {
      loadEmployees()
    })

    return {
      employees,
      showDialog,
      form,
      saveEmployee,
      editEmployee,
      deleteEmployee
    }
  }
}
</script>

