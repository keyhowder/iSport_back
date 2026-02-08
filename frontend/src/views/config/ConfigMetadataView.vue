<template>
  <div class="config-metadata-container">
    <!-- 页面标题和操作按钮 -->
    <div class="page-header">
      <h2>配置元数据管理</h2>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        创建配置元数据
      </el-button>
    </div>
    
    <!-- 搜索和筛选 -->
    <div class="search-filter">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-input
            v-model="searchQuery"
            placeholder="搜索配置编码或名称"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>
        <el-col :span="6">
          <el-select v-model="filterCategory" placeholder="按分类筛选" clearable>
            <el-option
              v-for="category in categories"
              :key="category"
              :label="category"
              :value="category"
            />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-select v-model="filterStatus" placeholder="按状态筛选" clearable>
            <el-option label="激活" value="ACTIVE" />
            <el-option label="禁用" value="INACTIVE" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-button type="info" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-col>
      </el-row>
    </div>
    
    <!-- 配置元数据列表 -->
    <el-card class="list-card">
      <el-table
        v-loading="loading"
        :data="filteredMetadata"
        style="width: 100%"
        border
      >
        <el-table-column prop="code" label="配置编码" width="180" />
        <el-table-column prop="name" label="配置名称" width="200" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'">
              {{ scope.row.status === 'ACTIVE' ? '激活' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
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
              @click="handleDelete(scope.row.code)"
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
    </el-card>
    

    
    <!-- JSON模板对话框 -->
    <el-dialog
      v-model="jsonTemplateVisible"
      title="JSON结构模板"
      width="50%"
    >
      <el-card>
        <h4>基本JSON结构模板：</h4>
        <el-divider />
        <pre class="json-template">{{ jsonTemplate }}</pre>
        <h4 class="mt-4">示例：</h4>
        <el-divider />
        <pre class="json-template">{{ jsonExample }}</pre>
      </el-card>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="jsonTemplateVisible = false">关闭</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 可视化编辑器对话框 -->
    <el-dialog
      v-model="jsonEditorVisible"
      :title="formData.id ? '编辑配置元数据' : '创建配置元数据'"
      width="80%"
      height="80vh"
    >
      <div class="json-editor-container">
        <el-card>
          <div class="editor-header">
            <h4>配置元数据编辑</h4>
          </div>
          <el-divider />
          <div class="editor-content">
            <!-- 基本信息表单 -->
            <el-form :model="formData" label-width="120px" style="margin-bottom: 20px">
              <el-form-item label="配置编码" prop="code">
                <el-input v-model="formData.code" placeholder="请输入配置编码" :disabled="!!formData.id" />
              </el-form-item>
              <el-form-item label="配置名称" prop="name">
                <el-input v-model="formData.name" placeholder="请输入配置名称" />
              </el-form-item>
              <el-form-item label="分类" prop="category">
                <el-input v-model="formData.category" placeholder="请输入配置分类" />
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
                  placeholder="请输入配置描述"
                />
              </el-form-item>
            </el-form>
            
            <!-- 数据结构编辑 -->
            <div style="margin-top: 20px">
              <h4 style="margin-bottom: 16px">数据结构</h4>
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
                <el-table-column prop="type" label="字段类型" width="120">
                  <template #default="scope">
                    <el-select v-model="scope.row.type" placeholder="请选择类型">
                      <el-option label="字符串" value="string" />
                      <el-option label="数字" value="number" />
                      <el-option label="布尔值" value="boolean" />
                      <el-option label="数组" value="array" />
                      <el-option label="对象" value="object" />
                      <el-option label="枚举" value="enum" />
                    </el-select>
                  </template>
                </el-table-column>
                <el-table-column prop="description" label="字段描述">
                  <template #default="scope">
                    <el-input v-model="scope.row.description" placeholder="请输入字段描述" />
                  </template>
                </el-table-column>
                <el-table-column prop="required" label="是否必填" width="100">
                  <template #default="scope">
                    <el-switch v-model="scope.row.required" />
                  </template>
                </el-table-column>
                <el-table-column label="枚举值" min-width="200">
                  <template #default="scope">
                    <div v-if="scope.row.type === 'enum'">
                      <el-button 
                        size="small" 
                        type="primary" 
                        @click="showEnumEditor(scope.row)"
                        style="margin-bottom: 8px"
                      >
                        <el-icon><Edit /></el-icon>
                        编辑枚举值
                      </el-button>
                      <div v-if="scope.row.enumValues && scope.row.enumValues.length > 0" class="enum-values-preview">
                        <span class="enum-count">已设置 {{ scope.row.enumValues.length }} 个枚举值：</span>
                        <el-tag 
                          v-for="(item, index) in scope.row.enumValues.slice(0, 3)" 
                          :key="index"
                          size="small"
                          style="margin-right: 8px; margin-bottom: 4px"
                        >
                          {{ item.value }}: {{ item.description || '无描述' }}
                        </el-tag>
                        <el-tag v-if="scope.row.enumValues.length > 3" size="small" type="info">
                          等{{ scope.row.enumValues.length }}个
                        </el-tag>
                      </div>
                      <div v-else class="enum-empty">
                        <el-tag size="small" type="warning">
                          未设置枚举值
                        </el-tag>
                      </div>
                    </div>
                    <span v-else>-</span>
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
            placeholder="请输入JSON格式的数据结构定义"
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
            placeholder="生成的JSON格式数据结构定义"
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
    
    <!-- 枚举编辑器对话框 -->
    <el-dialog
      v-model="enumEditorVisible"
      title="编辑枚举值"
      width="60%"
    >
      <el-card>
        <div class="enum-editor-header">
          <h4>枚举值设置</h4>
          <el-button size="small" type="primary" @click="addEnumValue">
            <el-icon><Plus /></el-icon>
            添加枚举值
          </el-button>
        </div>
        <el-divider />
        <el-table :data="currentEnumValues" style="width: 100%" border>
          <el-table-column prop="value" label="枚举值" width="180">
            <template #default="scope">
              <el-input v-model="scope.row.value" placeholder="请输入枚举值" />
            </template>
          </el-table-column>
          <el-table-column prop="description" label="枚举描述">
            <template #default="scope">
              <el-input v-model="scope.row.description" placeholder="请输入枚举描述" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="scope">
              <el-button type="danger" size="small" @click="removeEnumValue(scope.$index)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="enumEditorVisible = false">取消</el-button>
          <el-button type="primary" @click="saveEnumValues">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Plus, Search, Edit, Delete, DocumentCopy, Refresh, Upload, Download } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { configMetadataApi } from '../../api/configApi'

// 数据状态
const metadataList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchQuery = ref('')
const filterCategory = ref('')
const filterStatus = ref('')
const categories = ref(['营销配置', '系统配置', '场地配置', '公告配置'])

// 对话框状态
const formData = ref({})
const jsonTemplateVisible = ref(false)
const jsonEditorVisible = ref(false)
const jsonFields = ref([])
const importDialogVisible = ref(false)
const importJsonValue = ref('')
const exportDialogVisible = ref(false)
const exportJsonValue = ref('')
// 枚举编辑器状态
const enumEditorVisible = ref(false)
const currentEnumField = ref(null)
const currentEnumValues = ref([])

// 表单验证规则
const rules = {
  code: [{ required: true, message: '请输入配置编码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
  category: [{ required: true, message: '请输入分类', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  dataStructure: [{ required: true, message: '请输入数据结构', trigger: 'blur' }]
}

// JSON模板
const jsonTemplate = ref(`{
  "type": "object",
  "properties": {
    "field1": {
      "type": "string",
      "description": "字段1描述"
    },
    "field2": {
      "type": "number",
      "description": "字段2描述"
    },
    "field3": {
      "type": "boolean",
      "description": "字段3描述"
    },
    "field4": {
      "type": "array",
      "items": {
        "type": "string"
      },
      "description": "字段4描述"
    }
  },
  "required": ["field1", "field2"]
}`)

const jsonExample = ref(`{
  "name": "优惠券模板",
  "type": "满减券",
  "value": 10,
  "expireDays": 30,
  "minSpend": 100,
  "applicableScenarios": ["online", "offline"]
}`)

// 筛选后的列表
const filteredMetadata = computed(() => {
  let result = metadataList.value
  
  // 搜索过滤
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(item => 
      item.code.toLowerCase().includes(query) || 
      item.name.toLowerCase().includes(query)
    )
  }
  
  // 分类过滤
  if (filterCategory.value) {
    result = result.filter(item => item.category === filterCategory.value)
  }
  
  // 状态过滤
  if (filterStatus.value) {
    result = result.filter(item => item.status === filterStatus.value)
  }
  
  return result
})

// 获取配置元数据列表
const getMetadataList = async () => {
  try {
    loading.value = true
    const data = await configMetadataApi.getAll()
    metadataList.value = data
    total.value = data.length
  } catch (error) {
    console.error('获取配置元数据列表失败:', error)
    ElMessage.error('获取配置元数据列表失败: ' + (error.message || '网络错误'))
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  getMetadataList()
}

// 分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  getMetadataList()
}

// 当前页码变化
const handleCurrentChange = (current) => {
  currentPage.value = current
  getMetadataList()
}

// 处理创建
const handleCreate = () => {
  // 初始化表单数据
  formData.value = {
    code: '',
    name: '',
    category: '',
    status: 'ACTIVE',
    description: '',
    dataStructure: ''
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
const handleDelete = (code) => {
  ElMessageBox.confirm('确定要删除此配置元数据吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(async () => {
      try {
        await configMetadataApi.delete(code)
        ElMessage.success('删除成功')
        getMetadataList()
      } catch (error) {
        ElMessage.error('删除失败: ' + error.message)
      }
    })
    .catch(() => {
      // 取消删除
    })
}



// 显示JSON模板
const showJsonTemplate = () => {
  jsonTemplateVisible.value = true
}

// 显示JSON编辑器
const showJsonEditor = () => {
  try {
    // 解析现有的数据结构
    if (formData.value.dataStructure) {
      const parsed = JSON.parse(formData.value.dataStructure)
      if (parsed.properties) {
        // 转换为表格格式
        jsonFields.value = Object.entries(parsed.properties).map(([name, prop]) => {
          const field = {
            name,
            type: prop.type || 'string',
            description: prop.description || '',
            required: parsed.required ? parsed.required.includes(name) : false
          }
          
          // 处理枚举类型
          if (prop.type === 'enum' && prop.enum && prop.enumDescriptions) {
            field.enumValues = prop.enum.map(value => ({
              value,
              description: prop.enumDescriptions[value] || ''
            }))
          }
          
          return field
        })
      } else {
        jsonFields.value = []
      }
    } else {
      jsonFields.value = []
    }
  } catch (error) {
    jsonFields.value = []
    ElMessage.warning('解析现有数据结构失败，将使用空结构')
  }
  jsonEditorVisible.value = true
}

// 添加字段
const addField = () => {
  jsonFields.value.push({
    name: '',
    type: 'string',
    description: '',
    required: false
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
    if (parsed.properties) {
      // 转换为表格格式
      jsonFields.value = Object.entries(parsed.properties).map(([name, prop]) => ({
        name,
        type: prop.type || 'string',
        description: prop.description || '',
        required: parsed.required ? parsed.required.includes(name) : false
      }))
      importDialogVisible.value = false
      ElMessage.success('导入成功')
    } else {
      ElMessage.error('JSON格式错误，缺少properties字段')
    }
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

// 显示枚举编辑器
const showEnumEditor = (field) => {
  currentEnumField.value = field
  // 初始化枚举值
  currentEnumValues.value = field.enumValues || []
  enumEditorVisible.value = true
}

// 添加枚举值
const addEnumValue = () => {
  currentEnumValues.value.push({
    value: '',
    description: ''
  })
}

// 删除枚举值
const removeEnumValue = (index) => {
  currentEnumValues.value.splice(index, 1)
}

// 保存枚举值
const saveEnumValues = () => {
  if (currentEnumField.value) {
    currentEnumField.value.enumValues = currentEnumValues.value
    enumEditorVisible.value = false
    ElMessage.success('枚举值保存成功')
  }
}

// 生成JSON
const generateJson = () => {
  const properties = {}
  const required = []
  
  jsonFields.value.forEach(field => {
    if (field.name) {
      properties[field.name] = {
        type: field.type,
        description: field.description
      }
      
      // 处理枚举类型
      if (field.type === 'enum' && field.enumValues) {
        properties[field.name].enum = field.enumValues.map(item => item.value)
        properties[field.name].enumDescriptions = field.enumValues.reduce((acc, item) => {
          acc[item.value] = item.description
          return acc
        }, {})
      }
      
      if (field.required) {
        required.push(field.name)
      }
    }
  })
  
  const json = {
    type: 'object',
    properties
  }
  
  if (required.length > 0) {
    json.required = required
  }
  
  return json
}

// 保存JSON
const saveJson = async () => {
  try {
    const json = generateJson()
    formData.value.dataStructure = JSON.stringify(json, null, 2)
    
    if (formData.value.id) {
      // 更新配置元数据
      await configMetadataApi.update(formData.value)
      ElMessage.success('更新成功')
    } else {
      // 创建配置元数据
      await configMetadataApi.create(formData.value)
      ElMessage.success('创建成功')
    }
    
    jsonEditorVisible.value = false
    // 刷新元数据列表
    getMetadataList()
  } catch (error) {
    ElMessage.error('保存失败: ' + (error.message || '服务器错误'))
  }
}

// 组件挂载时初始化数据
onMounted(() => {
  getMetadataList()
})
</script>

<style scoped>
.config-metadata-container {
  padding: 0;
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

.json-template {
  background-color: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  font-family: 'Courier New', Courier, monospace;
  font-size: 14px;
  line-height: 1.5;
  overflow-x: auto;
}

.mt-4 {
  margin-top: 16px;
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

/* 枚举值预览样式 */
.enum-values-preview {
  margin-top: 8px;
}

.enum-count {
  font-size: 12px;
  color: #666;
  display: block;
  margin-bottom: 4px;
}

.enum-empty {
  margin-top: 8px;
}

/* 枚举编辑器样式 */
.enum-editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.enum-editor-header h4 {
  margin: 0;
}

/* 查看对话框样式 */
:deep(.el-input__inner[monospace]) {
  font-family: 'Courier New', Courier, monospace;
}
</style>