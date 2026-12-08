# OPC UA Driver

Simple IoT ships an OPC UA client driver built on [Eclipse Milo](https://github.com/eclipse-milo). It reads OPC UA nodes on a schedule and reports them as telemetry, which is the usual way to bring factory / SCADA equipment that already exposes an OPC UA server into the platform.

## How it works

The platform acts as an OPC UA client. At the configured interval it connects to the server, reads the variables behind each `nodeId`, maps them onto TSL model properties and pushes them through the standard `messageUp` pipeline (InfluxDB persistence + rule chains + WebSocket push).

> The current implementation connects per poll and disconnects after reading; there is no long-lived session or subscription. It targets second-level (and slower) sampling cycles.

## Create a config

1. Go to **OPC UA -> OPC UA Driver**, click **Add Config**.
2. Select the associated device (must already exist with TSL properties defined).
3. Fill in the endpoint URL, e.g. `opc.tcp://192.168.1.100:4840`.
4. Pick the security mode (`NONE` / `SIGN` / `SIGN_ENCRYPT`) and optionally a username / password.
5. Fill in the node mapping JSON (see below), set the poll interval and save.

The scheduler registers the new poll task immediately after save; no restart is needed. The **Test** button in the list reloads that config and triggers one poll right away.

## Configuration fields

| Field | Description | Example |
|---|---|---|
| Device | Associated platform device | `PLC-01` |
| Endpoint URL | OPC UA server address | `opc.tcp://192.168.1.100:4840` |
| Security mode | `NONE` plaintext / `SIGN` / `SIGN_ENCRYPT` | `NONE` |
| Username / password | Optional, leave empty for anonymous | — |
| Interval (ms) | How often to poll, default 5000 | `5000` |
| Node map | JSON array defining which nodes to read | see below |
| Enabled | Whether polling is active | `true` |

## Node mapping explained

The node map is a JSON array. Each item defines "which node to read, how to interpret it, and which property it maps to":

```json
[
  { "identifier": "temperature", "nodeId": "ns=2;s=Channel1.Device1.Temperature", "dataType": "double", "scale": 1 },
  { "identifier": "pressure",    "nodeId": "ns=2;i=1003", "dataType": "int", "scale": 0.1 },
  { "identifier": "running",     "nodeId": "ns=2;s=Channel1.Device1.Running", "dataType": "bool" }
]
```

| Field | Type | Required | Description |
|---|---|---|---|
| `identifier` | string | yes | TSL model property identifier; must match a property defined on the device |
| `nodeId` | string | yes | OPC UA NodeId: `ns=2;i=123` (numeric), `ns=2;s=Name` (string), `ns=2;g=GUID`, `ns=2;b=Base64` |
| `dataType` | string | no | `int` / `int16` / `int32` / `uint16` / `uint32` / `float` / `float32` / `double` / `float64` / `bool` / `boolean`; defaults to `double` |
| `scale` | double | no | Scale factor, final value = raw × scale, default 1 |

**Note:** when `scale != 1.0` the data type is promoted to `DOUBLE` automatically.

## Finding NodeIds

NodeIds depend on the server's address space. Common ways to get them:

- Connect with [UaExpert](https://www.unified-automation.com/products/development-tools/uaexpert.html), browse the address space and copy the NodeId.
- Ask the PLC / device vendor for an address table (Siemens S7-1200/1500 OPC UA servers typically expose DB blocks as `ns=3;s="DB1"."Temperature"`).
- The namespace index in `ns=` is assigned by the server. It is usually stable across restarts of the same server but not guaranteed to be the same on a different one.

## Testing and troubleshooting

- **Test button**: reloads the config and polls once. Check the backend log for `OPC UA poll failed` / `OPC UA read failed`.
- **Connect timeout**: check the endpoint URL, that port 4840 is reachable, and whether the server restricts client IPs.
- **Security mode mismatch**: if the server only offers signed endpoints and you picked `NONE`, the client falls back to the first available endpoint. Pick the right mode explicitly.
- **BadNodeIdUnknown**: the `nodeId` does not exist or the `ns` index is wrong. Verify with UaExpert.
- **No data**: check that `identifier` matches the TSL property ID exactly.
- **Wrong values**: check `scale` and `dataType`.

## REST API

| Method | Path | Description |
|---|---|---|
| GET | `/opcua` | List configs, optional `deviceId` filter |
| GET | `/opcua/{id}` | Config detail |
| POST | `/opcua` | Create (polling starts automatically) |
| PUT | `/opcua` | Update (polling is re-registered) |
| DELETE | `/opcua/{id}` | Delete (stops polling first) |
| POST | `/opcua/{id}/test` | Trigger one poll immediately |
