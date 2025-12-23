<template>
  <div>
    <h2>会计报表</h2>
    
    <el-tabs v-model="activeTab">
      <el-tab-pane label="资产负债表" name="balance">
        <el-form :inline="true" style="margin-bottom: 20px">
          <el-form-item label="日期">
            <el-date-picker v-model="balanceDate" type="date" format="YYYY-MM-DD"></el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="generateBalanceSheet">生成报表</el-button>
          </el-form-item>
        </el-form>
        <el-table :data="balanceSheetDataList" v-if="balanceSheetData">
          <el-table-column prop="name" label="项目"></el-table-column>
          <el-table-column prop="balance" label="金额"></el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="利润表" name="income">
        <el-form :inline="true" style="margin-bottom: 20px">
          <el-form-item label="开始日期">
            <el-date-picker v-model="incomeStartDate" type="date" format="YYYY-MM-DD"></el-date-picker>
          </el-form-item>
          <el-form-item label="结束日期">
            <el-date-picker v-model="incomeEndDate" type="date" format="YYYY-MM-DD"></el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="generateIncomeStatement">生成报表</el-button>
          </el-form-item>
        </el-form>
        <div v-if="incomeStatementData">
          <h3>收入</h3>
          <el-table :data="incomeStatementData.revenues || []">
            <el-table-column prop="name" label="科目"></el-table-column>
            <el-table-column prop="balance" label="金额"></el-table-column>
          </el-table>
          <h3>费用</h3>
          <el-table :data="incomeStatementData.expenses || []">
            <el-table-column prop="name" label="科目"></el-table-column>
            <el-table-column prop="balance" label="金额"></el-table-column>
          </el-table>
          <h3>净利润: {{ incomeStatementData.netIncome }}</h3>
        </div>
      </el-tab-pane>

      <el-tab-pane label="现金流量表" name="cashflow">
        <el-form :inline="true" style="margin-bottom: 20px">
          <el-form-item label="开始日期">
            <el-date-picker v-model="cashFlowStartDate" type="date" format="YYYY-MM-DD"></el-date-picker>
          </el-form-item>
          <el-form-item label="结束日期">
            <el-date-picker v-model="cashFlowEndDate" type="date" format="YYYY-MM-DD"></el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="generateCashFlowStatement">生成报表</el-button>
          </el-form-item>
        </el-form>
        <div v-if="cashFlowStatementData">
          <h3>现金流量: {{ cashFlowStatementData.cashFlow }}</h3>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import { ref } from 'vue'
import api from '../api'
import { ElMessage } from 'element-plus'

export default {
  name: 'Reports',
  setup() {
    const activeTab = ref('balance')
    const balanceDate = ref(new Date())
    const incomeStartDate = ref(new Date())
    const incomeEndDate = ref(new Date())
    const cashFlowStartDate = ref(new Date())
    const cashFlowEndDate = ref(new Date())
    
    const balanceSheetData = ref(null)
    const incomeStatementData = ref(null)
    const cashFlowStatementData = ref(null)
    
    const balanceSheetDataList = ref([])

    const generateBalanceSheet = async () => {
      try {
        const dateStr = balanceDate.value.toISOString().split('T')[0]
        const response = await api.get(`/reports/balance-sheet?date=${dateStr}`)
        balanceSheetData.value = response.data
        // 将报表数据转换为数组格式
        const list = []
        if (response.data.assets) {
          list.push(...response.data.assets.map(item => ({ name: item.name, balance: item.balance })))
        }
        if (response.data.liabilities) {
          list.push(...response.data.liabilities.map(item => ({ name: item.name, balance: item.balance })))
        }
        if (response.data.equity) {
          list.push(...response.data.equity.map(item => ({ name: item.name, balance: item.balance })))
        }
        balanceSheetDataList.value = list
      } catch (error) {
        ElMessage.error('生成报表失败')
        balanceSheetDataList.value = []
      }
    }

    const generateIncomeStatement = async () => {
      try {
        const startStr = incomeStartDate.value.toISOString().split('T')[0]
        const endStr = incomeEndDate.value.toISOString().split('T')[0]
        const response = await api.get(`/reports/income-statement?startDate=${startStr}&endDate=${endStr}`)
        incomeStatementData.value = {
          ...response.data,
          revenues: response.data.revenues || [],
          expenses: response.data.expenses || []
        }
      } catch (error) {
        ElMessage.error('生成报表失败')
        incomeStatementData.value = null
      }
    }

    const generateCashFlowStatement = async () => {
      try {
        const startStr = cashFlowStartDate.value.toISOString().split('T')[0]
        const endStr = cashFlowEndDate.value.toISOString().split('T')[0]
        const response = await api.get(`/reports/cash-flow-statement?startDate=${startStr}&endDate=${endStr}`)
        cashFlowStatementData.value = {
          ...response.data,
          cashAccounts: Array.isArray(response.data.cashAccounts) ? response.data.cashAccounts : []
        }
      } catch (error) {
        ElMessage.error('生成报表失败')
        cashFlowStatementData.value = null
      }
    }

    return {
      activeTab,
      balanceDate,
      incomeStartDate,
      incomeEndDate,
      cashFlowStartDate,
      cashFlowEndDate,
      balanceSheetData,
      balanceSheetDataList,
      incomeStatementData,
      cashFlowStatementData,
      generateBalanceSheet,
      generateIncomeStatement,
      generateCashFlowStatement
    }
  }
}
</script>

