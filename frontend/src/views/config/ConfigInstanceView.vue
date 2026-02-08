<template>
  <div class="config-instance-container">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>配置实例管理</h2>
      <div class="header-actions">
        <!-- 展示模式切换 -->
        <el-radio-group v-model="displayMode" size="small" style="margin-right: 16px">
          <el-radio-button label="table">表格</el-radio-button>
          <el-radio-button label="card">卡片</el-radio-button>
        </el-radio-group>
        <el-button type="primary" @click="handleCreate(filterMetadataCode)">
        <el-icon><Plus /></el-icon>
        创建配置实例
      </el-button>
      </div>
    </div>
    
    <!-- 元数据信息展示 -->
    <el-card v-if="currentMetadata" class="metadata-info-card">
      <div class="metadata-info">
        <h3>{{ currentMetadata.name }}</h3>
        <el-divider />
        <el-row :gutter="20">
          <el-col :span="8">
            <div class="info-item">
              <span class="info-label">配置编码：</span>
              <span class="info-value">{{ currentMetadata.code }}</span>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="info-item">
              <span class="info-label">分类：</span>
              <span class="info-value">{{ currentMetadata.category }}</span>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="info-item">
              <span class="info-label">状态：</span>
              <el-tag :type="currentMetadata.status === 'ACTIVE' ? 'success' : 'danger'">
                {{ currentMetadata.status === 'ACTIVE' ? '激活' : '禁用' }}
              </el-tag>
            </div>
          </el-col>
        </el-row>
        <div class="info-item" style="margin-top: 10px">
          <span class="info-label">描述：</span>
          <span class="info-value">{{ currentMetadata.description }}</span>
        </div>
      </div>
    </el-card>
    
    <!-- 配置实例列表 -->
    <el-card class="list-card">
      <!-- 表格展示模式 -->
      <template v-if="displayMode === 'table'">
        <el-table
          v-loading="loading"
          :data="filteredInstances"
          style="width: 100%"
          border
        >
          <!-- 固定列 -->
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="配置实例名称" width="200" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
                {{ scope.row.status === 'ACTIVE' ? '激活' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" width="250" show-overflow-tooltip />
          
          <!-- 动态生成的列 -->
          <el-table-column
            v-for="field in metadataFields"
            :key="field.name"
            :label="field.label"
            :width="150"
            class="dynamic-field-column"
          >
            <template #default="scope">
              <span>{{ getFieldValue(scope.row, field.name) }}</span>
            </template>
          </el-table-column>
          
          <el-table-column prop="createTime" label="创建时间" width="180" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="scope">
            <el-button
              size="small"
              type="primary"
              @click="handleEdit(scope.row)"
              style="margin-right: 8px"
            >
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button
              size="small"
              type="danger"
              @click="handleDelete(scope.row.id)"
            >
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
          </el-table-column>
        </el-table>
        
        <!-- 分页 -->
        <div class="pagination">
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
      </template>
      
      <!-- 卡片展示模式 -->
      <template v-else-if="displayMode === 'card'">
        <div v-loading="loading" class="card-container">
          <el-card
            v-for="instance in filteredInstances"
            :key="instance.id"
            class="instance-card"
            shadow="hover"
          >
            <div class="card-header">
              <h3>{{ instance.name }}</h3>
              <el-tag :type="instance.status === 'ACTIVE' ? 'success' : 'danger'">
                {{ instance.status === 'ACTIVE' ? '激活' : '禁用' }}
              </el-tag>
            </div>
            <el-divider />
            <div class="card-content">
              <div class="card-basic-info">
                <p><strong>ID：</strong>{{ instance.id }}</p>
                <p><strong>描述：</strong>{{ instance.description || '无' }}</p>
                <p><strong>创建时间：</strong>{{ instance.createTime }}</p>
              </div>
              <el-divider />
              <div class="card-config-data">
                <h4>配置数据：</h4>
                <el-descriptions :column="2" border size="small">
                  <el-descriptions-item
                    v-for="field in metadataFields"
                    :key="field.name"
                    :label="field.label"
                  >
                    {{ getFieldValue(instance, field.name) || '无' }}
                  </el-descriptions-item>
                </el-descriptions>
              </div>
            </div>
            <div class="card-actions">
              <el-button
                size="small"
                type="primary"
                @click="handleEdit(instance)"
                style="margin-right: 8px"
              >
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button
                size="small"
                type="danger"
                @click="handleDelete(instance.id)"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </el-card>
        </div>
        
        <!-- 卡片模式的分页 -->
        <div class="pagination">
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
      </template>
    </el-card>
    

    

    
    <!-- JSON编辑器对话框 -->
    <el-dialog
      v-model="jsonEditorVisible"
      :title="formData.id ? '编辑配置实例' : '创建配置实例'"
      width="80%"
      height="80vh"
    >
      <div class="json-editor-container">
        <el-card>
          <div class="editor-header">
            <h4>配置实例编辑</h4>
          </div>
          <el-divider />
          <div class="editor-content">
            <!-- 基本信息表单 -->
            <el-form :model="formData" label-width="120px" style="margin-bottom: 20px">
              <el-form-item label="配置元数据" prop="metadataCode">
                <el-select v-model="formData.metadataCode" placeholder="请选择配置元数据" :disabled="!!formData.metadataCode">
                  <el-option
                    v-for="metadata in metadataList"
                    :key="metadata.code"
                    :label="metadata.name"
                    :value="metadata.code"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="配置实例名称" prop="name">
                <el-input v-model="formData.name" placeholder="请输入配置实例名称" />
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <el-select v-model="formData.status" placeholder="请选择状态">
                  <el-option label="激活" value="ACTIVE" />
                  <el-option label="禁用" value="INACTIVE" />
                </el-select>
              </el-form-item>
              <el-form-item label="描述" prop="description">
                <el-input
                  v-model="formData.description"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入配置实例描述"
                />
              </el-form-item>
            </el-form>
            
            <!-- 配置数据编辑 -->
            <div style="margin-top: 20px">
              <h4 style="margin-bottom: 16px">配置数据</h4>
              <div style="display: flex; gap: 8px; margin-bottom: 16px">
                <el-button type="primary" size="small" @click="addField">
                  <el-icon><Plus /></el-icon>
                  添加字段
                </el-button>
                <el-button type="success" size="small" @click="importJson">
                  <el-icon><Upload /></el-icon>
                  导入JSON
                </el-button>
                <el-button type="info" size="small" @click="exportJson">
                  <el-icon><Download /></el-icon>
                  导出JSON
                </el-button>
              </div>
              <el-table :data="jsonFields" style="width: 100%" border>
                <el-table-column prop="name" label="字段名称" width="180">
                  <template #default="scope">
                    <el-input v-model="scope.row.name" placeholder="请输入字段名称" />
                  </template>
                </el-table-column>
                <el-table-column prop="value" label="字段值" width="200">
                  <template #default="scope">
                    <el-input v-model="scope.row.value" placeholder="请输入字段值" />
                  </template>
                </el-table-column>
                <el-table-column prop="description" label="字段描述">
                  <template #default="scope">
                    <el-input v-model="scope.row.description" placeholder="请输入字段描述" />
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="100" fixed="right">
                  <template #default="scope">
                    <el-button type="danger" size="small" @click="removeField(scope.$index)">
                      <el-icon><Delete /></el-icon>
                      删除
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
          <div class="editor-footer">
            <el-button @click="jsonEditorVisible = false">取消</el-button>
            <el-button type="primary" @click="saveJson">保存</el-button>
          </div>
        </el-card>
      </div>
    </el-dialog>
    
    <!-- 导入JSON对话框 -->
    <el-dialog
      v-model="importDialogVisible"
      title="导入JSON"
      width="60%"
    >
      <el-form>
        <el-form-item label="JSON数据">
          <el-input
            v-model="importJsonValue"
            type="textarea"
            :rows="10"
            placeholder="请输入JSON格式的配置数据"
            monospace
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="importDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmImport">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 导出JSON对话框 -->
    <el-dialog
      v-model="exportDialogVisible"
      title="导出JSON"
      width="60%"
    >
      <el-form>
        <el-form-item label="JSON数据">
          <el-input
            v-model="exportJsonValue"
            type="textarea"
            :rows="10"
            placeholder="生成的JSON格式配置数据"
            monospace
            readonly
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="exportDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 查看对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      title="查看配置实例"
      width="80%"
      height="80vh"
    >
      <div class="view-dialog-container">
        <el-card>
          <div class="view-header">
            <h3>{{ viewInstance.name }}</h3>
            <el-tag :type="viewInstance.status === 'ACTIVE' ? 'success' : 'danger'">
              {{ viewInstance.status === 'ACTIVE' ? '激活' : '禁用' }}
            </el-tag>
          </div>
          <el-divider />
          <div class="view-content">
            <div class="view-basic-info">
              <el-row :gutter="20">
                <el-col :span="12">
                  <p><strong>ID：</strong>{{ viewInstance.id }}</p>
                  <p><strong>配置元数据：</strong>{{ getMetadataName(viewInstance.metadataCode) }}</p>
                  <p><strong>描述：</strong>{{ viewInstance.description || '无' }}</p>
                </el-col>
                <el-col :span="12">
                  <p><strong>创建时间：</strong>{{ viewInstance.createTime }}</p>
                </el-col>
              </el-row>
            </div>
            <el-divider />
            <div class="view-config-data">
              <h4>配置数据：</h4>
              <pre class="config-data-json">{{ viewInstance.configData }}</pre>
            </div>
          </div>
        </el-card>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="viewDialogVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Plus, Search, Edit, Delete, Refresh, Upload, Download, View } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { configInstanceApi, configMetadataApi } from '../../api/configApi'

// 数据状态
const route = useRoute()
const instanceList = ref([])
const metadataList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterMetadataCode = ref('')
const filterStatus = ref('')
const currentMetadata = ref(null)
const metadataFields = ref([])
const displayMode = ref('table')

// 对话框状态
const formData = ref({})
const jsonEditorVisible = ref(false)
const jsonFields = ref([])
const importDialogVisible = ref(false)
const importJsonValue = ref('')
const exportDialogVisible = ref(false)
const exportJsonValue = ref('')

// 表单验证规则
const rules = {
  metadataCode: [{ required: true, message: '请选择配置元数据', trigger: 'change' }],
  name: [{ required: true, message: '请输入配置实例名称', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  configData: [{ required: true, message: '请输入配置数据', trigger: 'blur' }]
}

// 筛选后的列表
const filteredInstances = computed(() => {
  let result = instanceList.value
  
  // 配置元数据过滤
  if (filterMetadataCode.value) {
    result = result.filter(item => item.metadataCode === filterMetadataCode.value)
  }
  
  // 状态过滤
  if (filterStatus.value) {
    result = result.filter(item => item.status === filterStatus.value)
  }
  
  return result
})

// 获取配置实例列表
const getInstanceList = async () => {
  try {
    loading.value = true
    let data
    if (filterMetadataCode.value) {
      // 根据配置元数据编码获取配置实例
      data = await configInstanceApi.getByMetadataCode(filterMetadataCode.value)
    } else {
      // 获取所有配置实例
      data = await configInstanceApi.getAll()
    }
    instanceList.value = data
    total.value = data.length
  } catch (error) {
    console.error('获取配置实例列表失败:', error)
    ElMessage.error('获取配置实例列表失败: ' + (error.message || '网络错误'))
  } finally {
    loading.value = false
  }
}

// 获取配置元数据列表
const getMetadataList = async () => {
  try {
    const data = await configMetadataApi.getAll()
    metadataList.value = data
  } catch (error) {
    console.error('获取配置元数据列表失败:', error)
    ElMessage.error('获取配置元数据列表失败: ' + (error.message || '网络错误'))
  }
}

// 根据配置元数据编码获取名称
const getMetadataName = (code) => {
  const metadata = metadataList.value.find(item => item.code === code)
  return metadata ? metadata.name : code
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  getInstanceList()
}

// 分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  getInstanceList()
}

// 当前页码变化
const handleCurrentChange = (current) => {
  currentPage.value = current
  getInstanceList()
}

// 处理创建
const handleCreate = (metadataCode = '') => {
  // 初始化表单数据
  formData.value = {
    metadataCode: metadataCode,
    name: '',
    status: 'ACTIVE',
    description: '',
    configData: '{}'
  }
  // 打开可视化编辑器
  showJsonEditor()
}

// 处理编辑
const handleEdit = (row) => {
  // 直接打开可视化编辑器
  formData.value = { ...row }
  showJsonEditor()
}

// 处理删除
const handleDelete = (id) => {
  ElMessageBox.confirm('确定要删除此配置实例吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await configInstanceApi.delete(id)
        ElMessage.success('删除成功')
        getInstanceList()
      } catch (error) {
        ElMessage.error('删除失败: ' + error.message)
      }
    })
    .catch(() => {
      // 取消删除
    })
}

// 显示JSON编辑器
const showJsonEditor = () => {
  try {
    // 解析现有的配置数据
    if (formData.value.configData) {
      const parsed = JSON.parse(formData.value.configData)
      // 转换为表格格式
      jsonFields.value = Object.entries(parsed).map(([name, value]) => ({
        name,
        value: String(value),
        description: ''
      }))
    } else {
      jsonFields.value = []
    }
    
    // 如果选择了元数据，根据元数据结构生成表单字段
    if (formData.value.metadataCode) {
      const metadata = metadataList.value.find(item => item.code === formData.value.metadataCode)
      if (metadata && metadata.dataStructure) {
        try {
          const dataStructure = JSON.parse(metadata.dataStructure)
          if (dataStructure.properties) {
            // 获取现有的字段名
            const existingFieldNames = new Set(jsonFields.value.map(field => field.name))
            
            // 遍历元数据的properties，添加缺失的字段
            Object.entries(dataStructure.properties).forEach(([name, prop]) => {
              if (!existingFieldNames.has(name)) {
                jsonFields.value.push({
                  name,
                  value: '',
                  description: prop.description || ''
                })
              }
            })
          }
        } catch (error) {
          console.error('解析元数据结构失败:', error)
        }
      }
    }
  } catch (error) {
    jsonFields.value = []
    ElMessage.warning('解析现有配置数据失败，将使用空结构')
  }
  jsonEditorVisible.value = true
}

// 添加字段
const addField = () => {
  jsonFields.value.push({
    name: '',
    value: '',
    description: ''
  })
}

// 删除字段
const removeField = (index) => {
  jsonFields.value.splice(index, 1)
}

// 导入JSON
const importJson = () => {
  importJsonValue.value = ''
  importDialogVisible.value = true
}

// 确认导入
const confirmImport = () => {
  try {
    const parsed = JSON.parse(importJsonValue.value)
    // 转换为表格格式
    jsonFields.value = Object.entries(parsed).map(([name, value]) => ({
      name,
      value: String(value),
      description: ''
    }))
    importDialogVisible.value = false
    ElMessage.success('导入成功')
  } catch (error) {
    ElMessage.error('JSON格式错误')
  }
}

// 导出JSON
const exportJson = () => {
  try {
    const json = generateJson()
    exportJsonValue.value = JSON.stringify(json, null, 2)
    exportDialogVisible.value = true
  } catch (error) {
    ElMessage.error('导出失败: ' + error.message)
  }
}

// 生成JSON
const generateJson = () => {
  const json = {}
  jsonFields.value.forEach(field => {
    if (field.name) {
      // 尝试转换值的类型
      let value = field.value
      try {
        // 尝试解析为数字
        if (!isNaN(value) && value !== '') {
          value = Number(value)
        } else if (value === 'true') {
          value = true
        } else if (value === 'false') {
          value = false
        } else if (value === 'null') {
          value = null
        } else if (value.startsWith('{') || value.startsWith('[')) {
          // 尝试解析为对象或数组
          value = JSON.parse(value)
        }
      } catch (error) {
        // 如果解析失败，保持字符串格式
      }
      json[field.name] = value
    }
  })
  return json
}

// 保存JSON
const saveJson = async () => {
  try {
    const json = generateJson()
    
    // 校验配置数据
    if (!validateConfigData(json)) {
      return
    }
    
    formData.value.configData = JSON.stringify(json, null, 2)
    
    if (formData.value.id) {
      // 更新配置实例
      await configInstanceApi.update(formData.value)
      ElMessage.success('更新成功')
    } else {
      // 创建配置实例
      await configInstanceApi.create(formData.value)
      ElMessage.success('创建成功')
    }
    
    jsonEditorVisible.value = false
    // 刷新实例列表
    getInstanceList()
  } catch (error) {
    ElMessage.error('保存失败: ' + (error.message || '服务器错误'))
  }
}

// 校验配置数据
const validateConfigData = (configData) => {
  // 获取当前选择的元数据
  const metadataCode = formData.value.metadataCode
  if (!metadataCode) {
    ElMessage.error('请选择配置元数据')
    return false
  }
  
  const metadata = metadataList.value.find(item => item.code === metadataCode)
  if (!metadata || !metadata.dataStructure) {
    ElMessage.error('配置元数据信息不完整')
    return false
  }
  
  try {
    const dataStructure = JSON.parse(metadata.dataStructure)
    if (!dataStructure.properties) {
      ElMessage.error('配置元数据结构不完整')
      return false
    }
    
    // 校验必填字段
    if (dataStructure.required) {
      for (const fieldName of dataStructure.required) {
        if (configData[fieldName] === undefined || configData[fieldName] === null || configData[fieldName] === '') {
          ElMessage.error(`字段 "${fieldName}" 为必填字段`)  
          return false
        }
      }
    }
    
    // 校验字段类型和枚举值
    for (const [fieldName, fieldConfig] of Object.entries(dataStructure.properties)) {
      const value = configData[fieldName]
      
      // 字段存在时才进行校验
      if (value !== undefined && value !== null) {
        // 校验类型
        if (fieldConfig.type) {
          const isValidType = validateFieldType(value, fieldConfig.type)
          if (!isValidType) {
            ElMessage.error(`字段 "${fieldName}" 的类型不正确，期望类型为 ${fieldConfig.type}`)
            return false
          }
        }
        
        // 校验枚举值
        if (fieldConfig.type === 'enum' && fieldConfig.enum) {
          if (!fieldConfig.enum.includes(value)) {
            ElMessage.error(`字段 "${fieldName}" 的值不在枚举范围内`)
            return false
          }
        }
      }
    }
    
    return true
  } catch (error) {
    ElMessage.error('解析配置元数据结构失败: ' + error.message)
    return false
  }
}

// 校验字段类型
const validateFieldType = (value, expectedType) => {
  switch (expectedType) {
    case 'string':
      return typeof value === 'string'
    case 'number':
      return typeof value === 'number'
    case 'boolean':
      return typeof value === 'boolean'
    case 'array':
      return Array.isArray(value)
    case 'object':
      return typeof value === 'object' && value !== null && !Array.isArray(value)
    case 'enum':
      return true // 枚举值在另一个地方校验
    default:
      return true
  }
}




// 处理查看
const viewDialogVisible = ref(false)
const viewInstance = ref({})

const handleView = (instance) => {
  viewInstance.value = { ...instance }
  viewDialogVisible.value = true
}





// 获取当前元数据信息
const getCurrentMetadata = () => {
  if (filterMetadataCode.value) {
    const metadata = metadataList.value.find(item => item.code === filterMetadataCode.value)
    currentMetadata.value = metadata
    if (metadata && metadata.dataStructure) {
      parseMetadataFields(metadata.dataStructure)
    } else {
      metadataFields.value = []
    }
  } else {
    currentMetadata.value = null
    metadataFields.value = []
  }
}

// 解析元数据字段
const parseMetadataFields = (dataStructure) => {
  try {
    const parsed = JSON.parse(dataStructure)
    if (parsed.properties) {
      metadataFields.value = Object.entries(parsed.properties).map(([name, prop]) => ({
        name,
        label: prop.description || name,
        type: prop.type || 'string',
        // 处理枚举类型的枚举值和描述
        enumValues: prop.type === 'enum' ? prop.enum : undefined,
        enumDescriptions: prop.type === 'enum' ? prop.enumDescriptions : undefined
      }))
    } else {
      metadataFields.value = []
    }
  } catch (error) {
    metadataFields.value = []
    console.error('解析数据结构失败:', error)
  }
}

// 获取字段值
const getFieldValue = (row, fieldName) => {
  try {
    const configData = JSON.parse(row.configData)
    const value = configData[fieldName]
    
    if (value === undefined || value === null) {
      return ''
    }
    
    // 查找对应的字段配置，检查是否是枚举类型
    const fieldConfig = metadataFields.value.find(field => field.name === fieldName)
    if (fieldConfig && fieldConfig.type === 'enum' && fieldConfig.enumDescriptions) {
      // 如果是枚举类型，尝试返回枚举描述
      return fieldConfig.enumDescriptions[value] || value
    }
    
    return value
  } catch (error) {
    return ''
  }
}

// 处理路由参数
const handleRouteParams = () => {
  if (route.query.metadataCode) {
    filterMetadataCode.value = route.query.metadataCode
    // 更新当前元数据信息
    getCurrentMetadata()
  }
}

// 监听路由变化
watch(
  () => route.fullPath,
  (newPath) => {
    // 检查是否是从配置元数据分类导航切换到了配置管理/配置实例
    if (newPath === '/config/instance') {
      // 重置filterMetadataCode
      filterMetadataCode.value = ''
      currentMetadata.value = null
      metadataFields.value = []
    } else {
      // 处理路由参数
      handleRouteParams()
    }
    getInstanceList()
  },
  { immediate: true }
)

// 组件挂载时初始化数据
onMounted(async () => {
  await getMetadataList()
  handleRouteParams()
  getCurrentMetadata()
  await getInstanceList()
})
</script>

<style scoped>
.config-instance-container {
  padding: 0;
}

.metadata-info-card {
  margin-bottom: 20px;
}

.metadata-info h3 {
  margin-top: 0;
  margin-bottom: 10px;
  color: #1890ff;
}

.info-item {
  margin-bottom: 8px;
}

.info-label {
  display: inline-block;
  width: 80px;
  color: #666;
  font-weight: 500;
}

.info-value {
  color: #333;
}

/* 调整表格样式 */
:deep(.el-table__row:hover) {
  background-color: #f5f7fa !important;
}

:deep(.el-table__header th) {
  background-color: #fafafa !important;
  font-weight: 600 !important;
}

/* 动态生成列的高亮样式 */
:deep(.dynamic-field-column .cell) {
  color: #1890ff;
  font-weight: 500;
}

:deep(.dynamic-field-column.el-table__header th) {
  background-color: #e6f7ff !important;
  color: #1890ff !important;
  font-weight: 600 !important;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #333;
}

.header-actions {
  display: flex;
  align-items: center;
}

.header-actions .el-radio-group {
  margin-right: 16px;
}

/* 卡片模式样式 */
.card-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(450px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.instance-card {
  transition: all 0.3s ease;
}

.instance-card:hover {
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.card-content {
  margin-bottom: 16px;
}

.card-basic-info p {
  margin: 8px 0;
  line-height: 1.5;
}

.card-config-data h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
  color: #666;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

/* 响应式调整 */
@media screen and (max-width: 768px) {
  .card-container {
    grid-template-columns: 1fr;
  }
}

.search-filter {
  margin-bottom: 20px;
}

.list-card {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.dialog-footer {
  width: 100%;
  display: flex;
  justify-content: flex-end;
}

.json-editor-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.editor-header h4 {
  margin: 0;
}

.editor-content {
  flex: 1;
  margin-bottom: 16px;
}

.editor-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

/* 查看对话框样式 */
.view-dialog-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.view-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.view-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.view-content {
  flex: 1;
  overflow-y: auto;
}

.view-basic-info p {
  margin: 8px 0;
  line-height: 1.5;
}

.view-config-data h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
  color: #666;
}

.config-data-json {
  background-color: #f5f7fa;
  padding: 16px;
  border-radius: 4px;
  font-family: 'Courier New', Courier, monospace;
  font-size: 14px;
  line-height: 1.5;
  overflow-x: auto;
  white-space: pre-wrap;
  word-break: break-all;
}

/* 等宽字体 */
:deep(.el-input__inner[monospace]) {
  font-family: 'Courier New', Courier, monospace;
}
</style>