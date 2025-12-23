<template>
  <div>
    <h2>销售单管理</h2>
    <el-button type="primary" @click="showDialog = true">新增销售单</el-button>
    
    <el-table :data="salesInvoices" style="margin-top: 20px">
      <el-table-column prop="invoiceNumber" label="发票号" width="150"></el-table-column>
      <el-table-column prop="customer.name" label="客户"></el-table-column>
      <el-table-column prop="invoiceDate" label="发票日期" width="120"></el-table-column>
      <el-table-column prop="totalAmount" label="总金额" width="120">
        <template #default="scope">
          {{ scope.row.totalAmount }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          {{ getStatusName(scope.row.status) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="viewInvoice(scope.row)">查看</el-button>
          <el-button size="small" type="danger" @click="deleteInvoice(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="销售单" width="800px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="发票号">
          <el-input v-model="form.invoiceNumber"></el-input>
        </el-form-item>
        <el-form-item label="客户">
          <el-select v-model="form.customerId" placeholder="请选择客户">
            <el-option v-for="cus in customers" :key="cus.id" :label="cus.name" :value="cus.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="发票日期">
          <el-date-picker v-model="form.invoiceDate" type="date" format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="发票项">
          <el-button @click="addItem">添加项</el-button>
          <el-table :data="form.items" style="margin-top: 10px">
            <el-table-column label="描述">
              <template #default="scope">
                <el-input v-model="scope.row.description"></el-input>
              </template>
            </el-table-column>
            <el-table-column label="数量">
              <template #default="scope">
                <el-input-number v-model="scope.row.quantity" :precision="2"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="单价">
              <template #default="scope">
                <el-input-number v-model="scope.row.unitPrice" :precision="2"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="操作">
              <template #default="scope">
                <el-button size="small" type="danger" @click="removeItem(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveInvoice">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'SalesInvoices',
  setup() {
    const salesInvoices = ref([])
    const customers = ref([])
    const showDialog = ref(false)
    const form = ref({
      id: null,
      invoiceNumber: '',
      customerId: null,
      invoiceDate: new Date(),
      items: []
    })

    const loadSalesInvoices = async () => {
      try {
        const response = await api.get('/sales-invoices')
        salesInvoices.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载失败')
        salesInvoices.value = []
      }
    }

    const loadCustomers = async () => {
      try {
        const response = await api.get('/customers')
        customers.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载客户失败')
        customers.value = []
      }
    }

    const addItem = () => {
      form.value.items.push({
        description: '',
        quantity: 1,
        unitPrice: 0
      })
    }

    const removeItem = (index) => {
      form.value.items.splice(index, 1)
    }

    const saveInvoice = async () => {
      try {
        const invoiceData = {
          ...form.value,
          customer: { id: form.value.customerId },
          items: form.value.items
        }

        if (form.value.id) {
          await api.put(`/sales-invoices/${form.value.id}`, invoiceData)
        } else {
          await api.post('/sales-invoices', invoiceData)
        }
        showDialog.value = false
        loadSalesInvoices()
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    const viewInvoice = (row) => {
      form.value = { ...row }
      form.value.customerId = row.customer?.id
      form.value.items = Array.isArray(row.items) ? row.items : []
      showDialog.value = true
    }

    const deleteInvoice = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除吗？', '提示', {
          type: 'warning'
        })
        await api.delete(`/sales-invoices/${id}`)
        loadSalesInvoices()
        ElMessage.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    const getStatusName = (status) => {
      const map = {
        DRAFT: '草稿',
        ISSUED: '已开具',
        PAID: '已收款',
        CANCELLED: '已取消'
      }
      return map[status] || status
    }

    onMounted(() => {
      loadSalesInvoices()
      loadCustomers()
    })

    return {
      salesInvoices,
      customers,
      showDialog,
      form,
      addItem,
      removeItem,
      saveInvoice,
      viewInvoice,
      deleteInvoice,
      getStatusName
    }
  }
}
</script>

