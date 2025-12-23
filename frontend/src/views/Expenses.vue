<template>
  <div>
    <h2>费用管理</h2>
    <el-button type="primary" @click="showDialog = true">新增费用</el-button>
    
    <el-table :data="expenses" style="margin-top: 20px">
      <el-table-column prop="expenseNumber" label="费用单号" width="150"></el-table-column>
      <el-table-column prop="employee.name" label="员工"></el-table-column>
      <el-table-column prop="expenseDate" label="费用日期" width="120"></el-table-column>
      <el-table-column prop="amount" label="金额" width="120">
        <template #default="scope">
          {{ scope.row.amount }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          {{ getStatusName(scope.row.status) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="editExpense(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="deleteExpense(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="费用" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="费用单号">
          <el-input v-model="form.expenseNumber"></el-input>
        </el-form-item>
        <el-form-item label="员工">
          <el-select v-model="form.employeeId" placeholder="请选择员工">
            <el-option v-for="emp in employees" :key="emp.id" :label="emp.name" :value="emp.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="费用科目">
          <el-select v-model="form.accountId" placeholder="请选择科目">
            <el-option v-for="acc in accounts" :key="acc.id" :label="acc.name" :value="acc.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="费用日期">
          <el-date-picker v-model="form.expenseDate" type="date" format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="金额">
          <el-input-number v-model="form.amount" :precision="2"></el-input-number>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveExpense">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'Expenses',
  setup() {
    const expenses = ref([])
    const employees = ref([])
    const accounts = ref([])
    const showDialog = ref(false)
    const form = ref({
      id: null,
      expenseNumber: '',
      employeeId: null,
      accountId: null,
      expenseDate: new Date(),
      amount: 0,
      description: '',
      status: 'PENDING'
    })

    const loadExpenses = async () => {
      try {
        const response = await api.get('/expenses')
        expenses.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载失败')
        expenses.value = []
      }
    }

    const loadEmployees = async () => {
      try {
        const response = await api.get('/employees')
        employees.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载员工失败')
        employees.value = []
      }
    }

    const loadAccounts = async () => {
      try {
        const response = await api.get('/accounts')
        const data = Array.isArray(response.data) ? response.data : []
        accounts.value = data.filter(a => a.type === 'EXPENSE')
      } catch (error) {
        ElMessage.error('加载科目失败')
        accounts.value = []
      }
    }

    const saveExpense = async () => {
      try {
        const expenseData = {
          ...form.value,
          employee: { id: form.value.employeeId },
          account: { id: form.value.accountId }
        }

        if (form.value.id) {
          await api.put(`/expenses/${form.value.id}`, expenseData)
        } else {
          await api.post('/expenses', expenseData)
        }
        showDialog.value = false
        loadExpenses()
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    const editExpense = (row) => {
      form.value = { ...row }
      form.value.employeeId = row.employee?.id
      form.value.accountId = row.account?.id
      showDialog.value = true
    }

    const deleteExpense = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除吗？', '提示', {
          type: 'warning'
        })
        await api.delete(`/expenses/${id}`)
        loadExpenses()
        ElMessage.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    const getStatusName = (status) => {
      const map = {
        PENDING: '待审批',
        APPROVED: '已批准',
        PAID: '已支付',
        REJECTED: '已拒绝'
      }
      return map[status] || status
    }

    onMounted(() => {
      loadExpenses()
      loadEmployees()
      loadAccounts()
    })

    return {
      expenses,
      employees,
      accounts,
      showDialog,
      form,
      saveExpense,
      editExpense,
      deleteExpense,
      getStatusName
    }
  }
}
</script>

