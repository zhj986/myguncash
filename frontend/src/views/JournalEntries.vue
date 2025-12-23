<template>
  <div>
    <h2>做分录</h2>
    <el-button type="primary" @click="showDialog = true">新增分录</el-button>
    
    <el-table :data="journalEntries" style="margin-top: 20px">
      <el-table-column prop="entryNumber" label="凭证号" width="120"></el-table-column>
      <el-table-column prop="entryDate" label="凭证日期" width="120"></el-table-column>
      <el-table-column prop="description" label="摘要"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          {{ scope.row.status === 'POSTED' ? '已过账' : '草稿' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="viewEntry(scope.row)">查看</el-button>
          <el-button v-if="scope.row.status === 'DRAFT'" size="small" @click="postEntry(scope.row.id)">过账</el-button>
          <el-button v-if="scope.row.status === 'DRAFT'" size="small" type="danger" @click="deleteEntry(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showDialog" title="分录" width="800px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="凭证号">
          <el-input v-model="form.entryNumber"></el-input>
        </el-form-item>
        <el-form-item label="凭证日期">
          <el-date-picker v-model="form.entryDate" type="date" format="YYYY-MM-DD"></el-date-picker>
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="form.description"></el-input>
        </el-form-item>
        <el-form-item label="分录行">
          <el-button @click="addLine">添加行</el-button>
          <el-table :data="form.lines" style="margin-top: 10px">
            <el-table-column label="科目">
              <template #default="scope">
                <el-select v-model="scope.row.accountId" placeholder="请选择科目" @change="loadAccount(scope.row)">
                  <el-option v-for="acc in accounts" :key="acc.id" :label="acc.name" :value="acc.id"></el-option>
                </el-select>
              </template>
            </el-table-column>
            <el-table-column label="借方金额">
              <template #default="scope">
                <el-input-number v-model="scope.row.debitAmount" :precision="2"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="贷方金额">
              <template #default="scope">
                <el-input-number v-model="scope.row.creditAmount" :precision="2"></el-input-number>
              </template>
            </el-table-column>
            <el-table-column label="操作">
              <template #default="scope">
                <el-button size="small" type="danger" @click="removeLine(scope.$index)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="saveEntry">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'JournalEntries',
  setup() {
    const journalEntries = ref([])
    const accounts = ref([])
    const showDialog = ref(false)
    const form = ref({
      id: null,
      entryNumber: '',
      entryDate: new Date(),
      description: '',
      lines: []
    })

    const loadJournalEntries = async () => {
      try {
        const response = await api.get('/journal-entries')
        journalEntries.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载失败')
        journalEntries.value = []
      }
    }

    const loadAccounts = async () => {
      try {
        const response = await api.get('/accounts')
        accounts.value = Array.isArray(response.data) ? response.data : []
      } catch (error) {
        ElMessage.error('加载科目失败')
        accounts.value = []
      }
    }

    const addLine = () => {
      form.value.lines.push({
        accountId: null,
        debitAmount: 0,
        creditAmount: 0,
        description: ''
      })
    }

    const removeLine = (index) => {
      form.value.lines.splice(index, 1)
    }

    const loadAccount = async (line) => {
      if (line.accountId) {
        try {
          const response = await api.get(`/accounts/${line.accountId}`)
          line.account = response.data
        } catch (error) {
          ElMessage.error('加载科目失败')
        }
      }
    }

    const saveEntry = async () => {
      try {
        const entryData = {
          ...form.value,
          lines: form.value.lines.map(line => ({
            account: { id: line.accountId },
            debitAmount: line.debitAmount || 0,
            creditAmount: line.creditAmount || 0,
            description: line.description
          }))
        }

        if (form.value.id) {
          await api.put(`/journal-entries/${form.value.id}`, entryData)
        } else {
          await api.post('/journal-entries', entryData)
        }
        showDialog.value = false
        loadJournalEntries()
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '保存失败')
      }
    }

    const postEntry = async (id) => {
      try {
        await api.post(`/journal-entries/${id}/post`)
        loadJournalEntries()
        ElMessage.success('过账成功')
      } catch (error) {
        ElMessage.error('过账失败')
      }
    }

    const viewEntry = (row) => {
      form.value = { ...row }
      form.value.lines = Array.isArray(row.lines) ? row.lines.map(line => ({
        accountId: line.account?.id || null,
        debitAmount: line.debitAmount || 0,
        creditAmount: line.creditAmount || 0,
        description: line.description || ''
      })) : []
      showDialog.value = true
    }

    const deleteEntry = async (id) => {
      try {
        await ElMessageBox.confirm('确定要删除吗？', '提示', {
          type: 'warning'
        })
        await api.delete(`/journal-entries/${id}`)
        loadJournalEntries()
        ElMessage.success('删除成功')
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    onMounted(() => {
      loadJournalEntries()
      loadAccounts()
    })

    return {
      journalEntries,
      accounts,
      showDialog,
      form,
      addLine,
      removeLine,
      loadAccount,
      saveEntry,
      postEntry,
      viewEntry,
      deleteEntry
    }
  }
}
</script>

