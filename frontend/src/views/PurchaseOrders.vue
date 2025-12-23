<template>
  <div>
    <h2>采购订单管理</h2>
    <el-button type="primary" @click="showDialog = true">新增订单</el-button>
    
    <el-table :data="purchaseOrders" style="margin-top: 20px">
      <el-table-column prop="orderNumber" label="订单号" width="150"></el-table-column>
      <el-table-column prop="supplier.name" label="供应商"></el-table-column>
      <el-table-column prop="orderDate" label="订单日期" width="120"></el-table-column>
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
          <el-button size="small" @click="viewOrder(scope.row)">查看</el-button>
          <el-button size="small" type="danger" @click="deleteOrder(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="采购订单" width="800px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="订单号">
          <el-input v-model="form.orderNumber"></el-input>
        </el-form-item>
        <el-form-item label="供应商">
          <el-select v-model="form.supplierId" placeholder="请选择供应商">
            <el-option v-for="sup in suppliers" :key="sup.id" :label="sup.name" :value="sup.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="订单日期">
          <el-date-picker v-model="form.orderDate" type="date" format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="订单项">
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
        <el-button type="primary" @click="saveOrder">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'PurchaseOrders',
  setup() {
    const purchaseOrders = ref([])
    const suppliers = ref([])
    const showDialog = ref(false)
    const form = ref({
      id: null,
      orderNumber: '',
      supplierId: null,
      orderDate: new Date(),
      items: []
    })

    const loadPurchaseOrders = async () => {
      try {
        const response = await api.get('/purchase-orders')
        purchaseOrders.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载失败')
        purchaseOrders.value = []
      }
    }

    const loadSuppliers = async () => {
      try {
        const response = await api.get('/suppliers')
        suppliers.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载供应商失败')
        suppliers.value = []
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

    const saveOrder = async () => {
      try {
        const orderData = {
          ...form.value,
          supplier: { id: form.value.supplierId },
          items: form.value.items
        }

        if (form.value.id) {
          await api.put(`/purchase-orders/${form.value.id}`, orderData)
        } else {
          await api.post('/purchase-orders', orderData)
        }
        showDialog.value = false
        loadPurchaseOrders()
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    const viewOrder = (row) => {
      form.value = { ...row }
      form.value.supplierId = row.supplier?.id
      form.value.items = Array.isArray(row.items) ? row.items : []
      showDialog.value = true
    }

    const deleteOrder = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除吗？', '提示', {
          type: 'warning'
        })
        await api.delete(`/purchase-orders/${id}`)
        loadPurchaseOrders()
        ElMessage.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    const getStatusName = (status) => {
      const map = {
        PENDING: '待处理',
        RECEIVED: '已收货',
        PAID: '已付款',
        CANCELLED: '已取消'
      }
      return map[status] || status
    }

    onMounted(() => {
      loadPurchaseOrders()
      loadSuppliers()
    })

    return {
      purchaseOrders,
      suppliers,
      showDialog,
      form,
      addItem,
      removeItem,
      saveOrder,
      viewOrder,
      deleteOrder,
      getStatusName
    }
  }
}
</script>

