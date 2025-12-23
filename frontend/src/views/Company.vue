<template>
  <div>
    <h2>企业初始化</h2>
    <el-form :model="form" label-width="120px" style="max-width: 600px">
      <el-form-item label="企业名称">
        <el-input v-model="form.name"></el-input>
      </el-form-item>
      <el-form-item label="企业规模">
        <el-input v-model="form.scale"></el-input>
      </el-form-item>
      <el-form-item label="注册资金">
        <el-input-number v-model="form.registeredCapital" :precision="2"></el-input-number>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="saveCompany">保存</el-button>
        <el-button @click="loadCompany">加载</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import api from '../api'
import { ElMessage } from 'element-plus'

export default {
  name: 'Company',
  setup() {
    const form = ref({
      id: null,
      name: '',
      scale: '',
      registeredCapital: 0
    })

    const loadCompany = async () => {
      try {
        const response = await api.get('/companies')
        if (response.data && response.data.length > 0) {
          form.value = response.data[0]
        }
      } catch (error) {
        ElMessage.error('加载失败')
      }
    }

    const saveCompany = async () => {
      try {
        if (form.value.id) {
          await api.put(`/companies/${form.value.id}`, form.value)
        } else {
          const response = await api.post('/companies', form.value)
          form.value.id = response.data.id
        }
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }

    onMounted(() => {
      loadCompany()
    })

    return {
      form,
      loadCompany,
      saveCompany
    }
  }
}
</script>

