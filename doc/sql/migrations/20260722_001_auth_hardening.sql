-- Migration: P0-4 authentication hardening
-- Add force_change_pwd column, rotate the admin password away from the v0.1.0
-- factory default and force a change on next login.

ALTER TABLE tb_user ADD COLUMN IF NOT EXISTS force_change_pwd BOOLEAN NOT NULL DEFAULT false;

-- Rotate ONLY while admin still carries the factory default (123456). This guard makes
-- the file safe to re-run: an existing install adopting schema_migrations (first
-- `./deploy.sh migrate`) must not have its admin password reset.
UPDATE tb_user SET password = '$2a$10$6g2lLkAoNyU3e7Dfx2yfRe1I185SG52q/h.eB8WmyT.PJIxn0i6we',
                   force_change_pwd = true
WHERE username = 'admin'
  AND password = '$2a$10$2HnXpeo7MPQZdDKWca489uylXm1T1VS7OKSYR2jeFgdOFwuIKJJtq';
