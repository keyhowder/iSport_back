<template>
  <div class="coupon-container">
    <el-card class="coupon-card">
      <template #header>
        <div class="card-header">
          <el-icon><Ticket /></el-icon>
          <span>优惠券管理</span>
          <el-button type="primary" size="small" class="add-btn" @click="openAddDialog">
            <el-icon><Plus /></el-icon>
            新增优惠券
          </el-button>
        </div>
      </template>
      
      <div class="coupon-search">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="优惠券名称">
            <el-input v-model="searchForm.name" placeholder="请输入优惠券名称" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态">
              <el-option label="全部" value="" />
              <el-option label="启用" value="1" />
              <el-option label="禁用" value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <div class="coupon-table">
        <el-table :data="couponList" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="优惠券名称" />
          <el-table-column prop="type" label="类型" width="120">
            <template #default="scope">
              <el-tag size="small" :type="scope.row.type === '满减' ? 'primary' : 'success'">
                {{ scope.row.type }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="value" label="优惠金额" width="120" />
          <el-table-column prop="minAmount" label="最低消费" width="120" />
          <el-table-column prop="startTime" label="开始时间" width="180" />
          <el-table-column prop="endTime" label="结束时间" width="180" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-switch 
                v-model="scope.row.status" 
                active-value="1" 
                inactive-value="0"
                @change="handleStatusChange(scope.row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="scope">
              <el-button type="primary" size="small" @click="openEditDialog(scope.row)">
                编辑
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <div class="coupon-pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
    >
      <el-form :model="couponForm" label-width="100px">
        <el-form-item label="优惠券名称" prop="name">
          <el-input v-model="couponForm.name" placeholder="请输入优惠券名称" />
        </el-form-item>
        <el-form-item label="优惠券类型" prop="type">
          <el-select v-model="couponForm.type" placeholder="请选择优惠券类型">
            <el-option label="满减" value="满减" />
            <el-option label="折扣" value="折扣" />
          </el-select>
        </el-form-item>
        <el-form-item label="优惠金额" prop="value">
          <el-input v-model.number="couponForm.value" placeholder="请输入优惠金额" />
        </el-form-item>
        <el-form-item label="最低消费" prop="minAmount">
          <el-input v-model.number="couponForm.minAmount" placeholder="请输入最低消费" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="couponForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="couponForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="couponForm.status" active-value="1" inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { Ticket, Plus } from '@element-plus/icons-vue'

// 模拟优惠券数据
const couponList = ref([
  {
    id: 1,
    name: '新人优惠券',
    type: '满减',
    value: 10,
    minAmount: 100,
    startTime: '2024-01-01 00:00:00',
    endTime: '2024-12-31 23:59:59',
    status: '1'
  },
  {
    id: 2,
    name: '限时折扣券',
    type: '折扣',
    value: 8.5,
    minAmount: 50,
    startTime: '2024-01-01 00:00:00',
    endTime: '2024-12-31 23:59:59',
    status: '1'
  }
])

const total = ref(2)
const currentPage = ref(1)
const pageSize = ref(10)

// 搜索表单
const searchForm = reactive({
  name: '',
  status: ''
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增优惠券')
const couponForm = reactive({
  id: '',
  name: '',
  type: '满减',
  value: 0,
  minAmount: 0,
  startTime: '',
  endTime: '',
  status: '1'
})

// 打开新增对话框
const openAddDialog = () => {
  dialogTitle.value = '新增优惠券'
  Object.assign(couponForm, {
    id: '',
    name: '',
    type: '满减',
    value: 0,
    minAmount: 0,
    startTime: '',
    endTime: '',
    status: '1'
  })
  dialogVisible.value = true
}

// 打开编辑对话框
const openEditDialog = (row) => {
  dialogTitle.value = '编辑优惠券'
  Object.assign(couponForm, row)
  dialogVisible.value = true
}

// 保存
const handleSave = () => {
  if (couponForm.id) {
    // 编辑
    const index = couponList.value.findIndex(item => item.id === couponForm.id)
    if (index !== -1) {
      couponList.value[index] = { ...couponForm }
    }
  } else {
    // 新增
    const newCoupon = {
      ...couponForm,
      id: Date.now()
    }
    couponList.value.unshift(newCoupon)
    total.value++
  }
  dialogVisible.value = false
  ElMessage.success('操作成功')
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除该优惠券吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = couponList.value.findIndex(item => item.id === id)
    if (index !== -1) {
      couponList.value.splice(index, 1)
      total.value--
    }
    ElMessage.success('删除成功')
  }).catch(() => {
    // 取消删除
  })
}

// 状态变更
const handleStatusChange = (row) => {
  ElMessage.success('状态已更新')
}

// 查询
const handleSearch = () => {
  // 实际项目中这里会调用API查询数据
  ElMessage.info('查询功能开发中')
}

// 重置
const resetForm = () => {
  Object.assign(searchForm, {
    name: '',
    status: ''
  })
}

// 分页
const handleSizeChange = (size) => {
  pageSize.value = size
}

const handleCurrentChange = (current) => {
  currentPage.value = current
}

// 引入ElMessage和ElMessageBox
import { ElMessage, ElMessageBox } from 'element-plus'
</script>

<style scoped>
.coupon-container {
  padding: 20px;
}

.coupon-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-header span {
  margin-left: 8px;
  font-size: 16px;
  font-weight: 600;
}

.add-btn {
  margin-left: auto;
}

.coupon-search {
  margin-bottom: 20px;
}

.coupon-table {
  margin-bottom: 20px;
}

.coupon-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>