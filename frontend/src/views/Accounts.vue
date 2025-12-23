<template>
  <div>
    <h2>管理会计科目</h2>
    <el-button type="primary" @click="showDialog = true">新增科目</el-button>
    
    <el-table :data="accounts" style="margin-top: 20px">
      <el-table-column prop="code" label="科目代码" width="120"></el-table-column>
      <el-table-column prop="name" label="科目名称"></el-table-column>
      <el-table-column prop="type" label="科目类型" width="120">
        <template #default="scope">
          {{ getTypeName(scope.row.type) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" @click="editAccount(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteAccount(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="会计科目" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="科目代码">
          <el-input v-model="form.code"></el-input>
        </el-form-item>
        <el-form-item label="科目名称">
          <el-input v-model="form.name"></el-input>
        </el-form-item>
        <el-form-item label="科目类型">
          <el-select v-model="form.type" placeholder="请选择">
            <el-option label="资产" value="ASSET"></el-option>
            <el-option label="负债" value="LIABILITY"></el-option>
            <el-option label="所有者权益" value="EQUITY"></el-option>
            <el-option label="收入" value="REVENUE"></el-option>
            <el-option label="费用" value="EXPENSE"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAccount">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'Accounts',
  setup() {
    const accounts = ref([])
    const showDialog = ref(false)
    const form = ref({
      id: null,
      code: '',
      name: '',
      type: '',
      parent: null,
      isActive: true
    })

    const loadAccounts = async () => {
      try {
        const response = await api.get('/accounts')
        accounts.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载失败')
        accounts.value = []
      }
    }

    const saveAccount = async () => {
      try {
        if (form.value.id) {
          await api.put(`/accounts/${form.value.id}`, form.value)
        } else {
          await api.post('/accounts', form.value)
        }
        showDialog.value = false
        loadAccounts()
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    const editAccount = (row) => {
      form.value = { ...row }
      showDialog.value = true
    }

    const deleteAccount = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除吗？', '提示', {
          type: 'warning'
        })
        await api.delete(`/accounts/${id}`)
        loadAccounts()
        ElMessage.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    const getTypeName = (type) => {
      const map = {
        ASSET: '资产',
        LIABILITY: '负债',
        EQUITY: '所有者权益',
        REVENUE: '收入',
        EXPENSE: '费用'
      }
      return map[type] || type
    }

    onMounted(() => {
      loadAccounts()
    })

    return {
      accounts,
      showDialog,
      form,
      loadAccounts,
      saveAccount,
      editAccount,
      deleteAccount,
      getTypeName
    }
  }
}
</script>

