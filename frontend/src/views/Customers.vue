<template>
  <div>
    <h2>客户管理</h2>
    <el-button type="primary" @click="showDialog = true">新增客户</el-button>
    
    <el-table :data="customers" style="margin-top: 20px">
      <el-table-column prop="name" label="客户名称"></el-table-column>
      <el-table-column prop="code" label="客户代码" width="120"></el-table-column>
      <el-table-column prop="contact" label="联系人" width="120"></el-table-column>
      <el-table-column prop="phone" label="电话" width="150"></el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" @click="editCustomer(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteCustomer(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="客户" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="客户名称">
          <el-input v-model="form.name"></el-input>
        </el-form-item>
        <el-form-item label="客户代码">
          <el-input v-model="form.code"></el-input>
        </el-form-item>
        <el-form-item label="联系人">
          <el-input v-model="form.contact"></el-input>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone"></el-input>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email"></el-input>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="form.address" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveCustomer">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'Customers',
  setup() {
    const customers = ref([])
    const showDialog = ref(false)
    const form = ref({
      id: null,
      name: '',
      code: '',
      contact: '',
      phone: '',
      email: '',
      address: '',
      isActive: true
    })

    const loadCustomers = async () => {
      try {
        const response = await api.get('/customers')
        customers.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载失败')
        customers.value = []
      }
    }

    const saveCustomer = async () => {
      try {
        if (form.value.id) {
          await api.put(`/customers/${form.value.id}`, form.value)
        } else {
          await api.post('/customers', form.value)
        }
        showDialog.value = false
        loadCustomers()
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    const editCustomer = (row) => {
      form.value = { ...row }
      showDialog.value = true
    }

    const deleteCustomer = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除吗？', '提示', {
          type: 'warning'
        })
        await api.delete(`/customers/${id}`)
        loadCustomers()
        ElMessage.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    onMounted(() => {
      loadCustomers()
    })

    return {
      customers,
      showDialog,
      form,
      saveCustomer,
      editCustomer,
      deleteCustomer
    }
  }
}
</script>

