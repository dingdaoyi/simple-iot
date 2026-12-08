# Database migrations

`doc/sql/migrations/` is the **single source of truth** for every schema change
after the initial dump. `init.sql` is only the v0.1.0 baseline and is never
edited anymore — do not copy new tables into it.

| Scenario | What happens |
|---|---|
| Fresh install (`./deploy.sh deploy`) | The postgres container runs `init.sql`, then `migrate.sh` applies every file in `migrations/` on first boot. Nothing to do. |
| Upgrading an existing install (`./deploy.sh update`) | `update` now calls `./deploy.sh migrate` before rebuilding: files already recorded in `schema_migrations` are skipped, new ones are applied in filename order. |
| Manual / other hosting | `docker compose exec -T postgres sh /docker-entrypoint-initdb.d/migrate.sh`, or pipe the files into `psql` yourself in filename order. |

Rules for a new migration:

1. File name `YYYYMMDD_NNN_description.sql` (or `YYYYMMDD_NNN__description.sql`). Order matters.
2. Make it idempotent where cheap (`IF NOT EXISTS`), but do not rely on it — the
   tracker is what prevents re-application.
3. Never put data resets (passwords, seeds) in a migration without a guard; it
   will run on every existing install the first time `migrate` sees it.

## Index

| Date | File | Description |
|------------|--------------------------------------------|----------------------------------------|
| 2026-06-22 | `20260622_001_push_config_hmac.sql` | Add HMAC signing columns to push cfg. |
| 2026-07-09 | `20260709_001_push_log.sql` | `tb_push_log` delivery log. |
| 2026-07-14 | `20260714_001_device_group_tag.sql` | Device groups + tags (6 tables). |
| 2026-07-14 | `20260714_002_alarm_comment.sql` | `tb_alarm_comment`. |
| 2026-07-14 | `20260714_003_rule_execution_log.sql` | `tb_rule_execution_log`. |
| 2026-07-15 | `20260715_001_dashboard.sql` | `tb_dashboard` custom dashboards. |
| 2026-07-15 | `20260715_002_ota_firmware.sql` | `tb_firmware` + `tb_ota_task`. |
| 2026-07-15 | `20260715_003_modbus.sql` | `tb_modbus_config`. |
| 2026-07-20 | `20260720_001_webhook_ingress.sql` | `tb_webhook_ingress`. |
| 2026-07-22 | `20260722_001_auth_hardening.sql` | `force_change_pwd` + admin password rotation (one-shot, guarded by tracker). |
| 2026-07-22 | `20260722_002_device_shadow.sql` | `tb_device_shadow`. |
| 2026-07-22 | `20260722_003_audit_log.sql` | `tb_audit_log`. |
| 2026-07-23 | `20260723_001_sprint3_im_push_device_topology.sql` | `tb_im_push_config` + `tb_device.parent_id`. |
| 2026-08-03 | `V20260803__opcua_config.sql` | `tb_opcua_config`. |
