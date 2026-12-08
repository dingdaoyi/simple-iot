# OPC UA 驱动

Simple IoT 内置 OPC UA 客户端驱动（基于 [Eclipse Milo](https://github.com/eclipse-milo)），按设备定时读取 OPC UA 节点并自动上报为遥测数据。适用于工厂 / SCADA 场景中已有 OPC UA Server 的设备接入。

## 工作原理

平台作为 OPC UA Client，按配置的间隔连接服务器、读取 `nodeId` 对应的变量值，按映射写入物模型属性，通过 `messageUp` 进入标准数据管道（InfluxDB 持久化 + 规则链 + WebSocket 推送）。

> 当前实现为"每次轮询建连、读完即断"，不做长连接与订阅；适合秒级以上的采集周期。高频采集请调大 `intervalMs` 之外的关注点暂不支持（见 ROADMAP）。

## 创建配置

1. 进入 **OPC UA -> OPC UA 驱动** 页面，点击 **新增配置**。
2. 选择关联设备（设备需已创建并关联了物模型属性）。
3. 填写端点 URL，如 `opc.tcp://192.168.1.100:4840`。
4. 选择安全模式（`NONE` / `SIGN` / `SIGN_ENCRYPT`），按需填写用户名 / 密码。
5. 填写节点映射 JSON（见下方说明），设置轮询间隔，保存即可。

保存后调度器立即按新配置注册轮询任务，无需重启服务。列表中的 **测试** 按钮会重新加载该配置并立即触发一次轮询。

## 配置字段说明

| 字段 | 说明 | 示例 |
|---|---|---|
| 设备 | 关联平台中的设备 | `PLC-01` |
| 端点 URL | OPC UA Server 地址 | `opc.tcp://192.168.1.100:4840` |
| 安全模式 | `NONE` 明文 / `SIGN` 签名 / `SIGN_ENCRYPT` 签名+加密 | `NONE` |
| 用户名 / 密码 | 可选，匿名访问留空 | — |
| 轮询间隔(ms) | 多久读一次，默认 5000 | `5000` |
| 节点映射 | JSON 数组，定义读取哪些节点 | 见下方 |
| 启用 | 是否启用轮询 | `true` |

## 节点映射详解

节点映射是一个 JSON 数组，每项定义"读哪个节点、怎么解析、映射到哪个属性"：

```json
[
  { "identifier": "temperature", "nodeId": "ns=2;s=Channel1.Device1.Temperature", "dataType": "double", "scale": 1 },
  { "identifier": "pressure",    "nodeId": "ns=2;i=1003", "dataType": "int", "scale": 0.1 },
  { "identifier": "running",     "nodeId": "ns=2;s=Channel1.Device1.Running", "dataType": "bool" }
]
```

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `identifier` | string | 是 | 物模型属性标识符，必须与设备物模型中定义的属性 ID 一致 |
| `nodeId` | string | 是 | OPC UA NodeId，支持 `ns=2;i=123`（数字）、`ns=2;s=Name`（字符串）、`ns=2;g=GUID`、`ns=2;b=Base64` |
| `dataType` | string | 否 | `int` / `int16` / `int32` / `uint16` / `uint32` / `float` / `float32` / `double` / `float64` / `bool` / `boolean`，默认按 `double` 处理 |
| `scale` | double | 否 | 缩放系数，最终值 = 原始值 × scale，默认 1 |

**注意**：`scale != 1.0` 时，系统自动将数据类型提升为 `DOUBLE`。

## 获取 NodeId

NodeIds 依赖服务器的地址空间，常见获取方式：

- 用 [UaExpert](https://www.unified-automation.com/products/development-tools/uaexpert.html) 连接服务器浏览地址空间，复制 NodeId。
- 让 PLC / 设备厂商提供地址表（很多西门子 S7-1200/1500 的 OPC UA 服务器会把 DB 块暴露成 `ns=3;s="DB1"."Temperature"` 这种形式）。
- 注意命名空间索引 `ns=` 是服务器分配的，同一台服务器重启后一般不变，但换服务器不保证一致。

## 测试与排错

- **测试按钮**：配置列表中点"测试"会重新加载配置并立即轮询一次，观察后端日志 `OPC UA poll failed` / `OPC UA read failed` 定位。
- **连接超时**：检查端点 URL、端口 4840 是否可达，以及服务器是否限制了客户端 IP。
- **安全模式不匹配**：服务器只提供签名端点时选 `NONE` 会回退到第一个可用端点，建议显式选对模式。
- **读取报 BadNodeIdUnknown**：`nodeId` 不存在或 `ns` 索引不对，用 UaExpert 核对。
- **数据为空**：检查 `identifier` 是否与物模型属性 ID 完全一致。
- **值不对**：检查 `scale` 系数和 `dataType`。

## REST API

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/opcua` | 配置列表，可按 `deviceId` 过滤 |
| GET | `/opcua/{id}` | 配置详情 |
| POST | `/opcua` | 新增（保存后自动注册轮询） |
| PUT | `/opcua` | 修改（自动重新注册轮询） |
| DELETE | `/opcua/{id}` | 删除（先停轮询再删） |
| POST | `/opcua/{id}/test` | 立即触发一次轮询 |
