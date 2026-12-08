<script setup>
import { Plus, Refresh, Share } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { computed, onMounted, reactive, ref } from 'vue'
import { deviceListApi, productListApi } from '@/api/index'
import { opcuaAddApi, opcuaDeleteApi, opcuaListApi, opcuaTestApi, opcuaUpdateApi } from '@/api/opcua'
import IotTable from '@/components/IotTable.vue'
import PageHeader from '@/components/PageHeader.vue'

const SECURITY_MODES = [
  { value: 'NONE', label: 'NONE (明文)' },
  { value: 'SIGN', label: 'SIGN (签名)' },
  { value: 'SIGN_ENCRYPT', label: 'SIGN_ENCRYPT (签名+加密)' },
]

const loading = ref(false)
const list = ref([])
const products = ref([])
const devices = ref([])
const dialogVisible = ref(false)
const editing = ref(false)

const form = reactive({
  id: null,
  deviceId: null,
  endpointUrl: '',
  securityMode: 'NONE',
  username: '',
  password: '',
  intervalMs: 5000,
  enabled: true,
  nodeMapText: '[]',
})

function parseMap(raw) {
  if (Array.isArray(raw))
    return raw
  try {
    return JSON.parse(raw || '[]')
  }
  catch {
    return []
  }
}

const columns = computed(() => [
  {
    prop: 'deviceId',
    label: '设备',
    minWidth: 140,
    render({ row }) { return getDeviceName(row.deviceId) },
  },
  { prop: 'endpointUrl', label: '端点 URL', minWidth: 220 },
  {
    prop: 'securityMode',
    label: '安全模式',
    width: 120,
    render({ row }) { return row.securityMode || 'NONE' },
  },
  { prop: 'intervalMs', label: '间隔(ms)', width: 90 },
  {
    prop: 'nodeMap',
    label: '映射数',
    width: 70,
    render({ row }) { return parseMap(row.nodeMap).length },
  },
  {
    prop: 'enabled',
    label: '状态',
    width: 70,
    slot: 'enabled',
  },
  { prop: 'cz', slot: 'cz', width: 180, label: '操作', fixed: 'right' },
])

async function loadData() {
  loading.value = true
  const [cfgRes, prodRes] = await Promise.all([
    opcuaListApi({}),
    productListApi({}),
  ])
  list.value = cfgRes.data || []
  products.value = prodRes.data || []
  loading.value = false
}

async function loadDevices() {
  const res = await deviceListApi({})
  devices.value = res.data || []
}

function getDeviceName(deviceId) {
  const d = devices.value.find(d => d.id === deviceId)
  return d ? `${d.deviceName} (${d.deviceKey})` : deviceId
}

function onAdd() {
  editing.value = false
  Object.assign(form, {
    id: null,
    deviceId: null,
    endpointUrl: '',
    securityMode: 'NONE',
    username: '',
    password: '',
    intervalMs: 5000,
    enabled: true,
    nodeMapText: '[]',
  })
  loadDevices()
  dialogVisible.value = true
}

function onEdit(row) {
  editing.value = true
  Object.assign(form, {
    id: row.id,
    deviceId: row.deviceId,
    endpointUrl: row.endpointUrl,
    securityMode: row.securityMode || 'NONE',
    username: row.username || '',
    password: row.password || '',
    intervalMs: row.intervalMs,
    enabled: row.enabled,
    nodeMapText: JSON.stringify(parseMap(row.nodeMap), null, 2),
  })
  loadDevices()
  dialogVisible.value = true
}

async function onSubmit() {
  let parsedMap
  try {
    parsedMap = JSON.parse(form.nodeMapText)
    if (!Array.isArray(parsedMap))
      throw new Error('not array')
  }
  catch {
    ElMessage.error('节点映射必须是 JSON 数组')
    return
  }
  const payload = {
    id: form.id,
    deviceId: form.deviceId,
    endpointUrl: form.endpointUrl,
    securityMode: form.securityMode,
    username: form.username,
    password: form.password,
    intervalMs: form.intervalMs,
    enabled: form.enabled,
    nodeMap: JSON.stringify(parsedMap),
  }
  if (editing.value) {
    await opcuaUpdateApi(payload)
  }
  else {
    await opcuaAddApi(payload)
  }
  ElMessage.success(editing.value ? '修改成功' : '新增成功')
  dialogVisible.value = false
  loadData()
}

async function onDelete(id) {
  await ElMessageBox.confirm('确认删除此配置?', '提示', { type: 'warning' })
  await opcuaDeleteApi(id)
  ElMessage.success('删除成功')
  loadData()
}

async function onTest(id) {
  await opcuaTestApi(id)
  ElMessage.success('已触发轮询')
}

onMounted(loadData)
</script>

<template>
  <div class="page-container">
    <PageHeader
      title="OPC UA"
      subtitle="客户端轮询：平台做 Client，定时读取 OPC UA 节点映射到物模型属性（Eclipse Milo）"
      :icon="Share"
    >
      <template #actions>
        <el-button :icon="Refresh" @click="loadData">
          刷新
        </el-button>
        <el-button type="primary" :icon="Plus" @click="onAdd">
          新增配置
        </el-button>
      </template>
    </PageHeader>

    <IotTable
      :columns="columns"
      :data="list"
      :loading="loading"
      :is-page="false"
    >
      <template #enabled="{ row }">
        <el-tag :type="row.enabled ? 'success' : 'info'" size="small">
          {{ row.enabled ? '启用' : '禁用' }}
        </el-tag>
      </template>
      <template #cz="{ row }">
        <el-button link size="small" type="primary" @click="onEdit(row)">
          编辑
        </el-button>
        <el-button link size="small" type="success" @click="onTest(row.id)">
          测试
        </el-button>
        <el-button link size="small" type="danger" @click="onDelete(row.id)">
          删除
        </el-button>
      </template>
    </IotTable>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑配置' : '新增配置'" width="700px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="设备">
          <el-select v-model="form.deviceId" placeholder="选择设备" filterable style="width: 100%">
            <el-option v-for="d in devices" :key="d.id" :label="`${d.deviceName} (${d.deviceKey})`" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="端点 URL">
          <el-input v-model="form.endpointUrl" placeholder="opc.tcp://192.168.1.100:4840" />
        </el-form-item>
        <el-form-item label="安全模式">
          <el-select v-model="form.securityMode" style="width: 100%">
            <el-option v-for="m in SECURITY_MODES" :key="m.value" :label="m.label" :value="m.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="可选，匿名访问留空" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="可选" />
        </el-form-item>
        <el-form-item label="轮询间隔(ms)">
          <el-input-number v-model="form.intervalMs" :min="500" :step="1000" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" />
        </el-form-item>
        <el-form-item label="节点映射">
          <el-input
            v-model="form.nodeMapText"
            type="textarea"
            :rows="8"
            placeholder="[{&quot;identifier&quot;:&quot;temperature&quot;,&quot;nodeId&quot;:&quot;ns=2;s=Channel1.Device1.Temperature&quot;,&quot;dataType&quot;:&quot;double&quot;,&quot;scale&quot;:1}]"
          />
          <div class="form-tip">
            JSON 数组，每项: identifier(物模型标识符), nodeId(OPC UA NodeId, 如 ns=2;i=123 / ns=2;s=Name / ns=2;g=GUID), dataType(int/uint16/float/double/bool), scale(缩放系数, 默认 1)
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">
          取消
        </el-button>
        <el-button type="primary" @click="onSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.page-container {
  display: flex;
  flex-direction: column;
  gap: var(--space-xl);
  padding: var(--space-xl);
  min-height: 100vh;
}

.form-tip {
  margin-top: var(--space-xs);
  font-size: 12px;
  color: var(--iot-color-text-muted);
}
</style>
