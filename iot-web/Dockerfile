# 构建阶段
FROM node:20-alpine AS builder

WORKDIR /app

# 复制 package 文件
COPY package.json pnpm-lock.yaml ./

# npm 源, 可通过 --build-arg NPM_REGISTRY=... 或 compose 的 NPM_REGISTRY 环境变量覆盖 (国内用 https://registry.npmmirror.com)
ARG NPM_REGISTRY=https://registry.npmjs.org
# 安装 pnpm 并下载依赖
# pin pnpm 9: 与 CI (pnpm/action-setup version: 9) 和 lockfileVersion 9.0 对齐。
# 不 pin 会装到 pnpm 11, 它默认拒绝执行依赖的 build script (ERR_PNPM_IGNORED_BUILDS) 导致 install 失败。
RUN npm config set registry "$NPM_REGISTRY" && \
    npm install -g pnpm@9 && \
    pnpm install --frozen-lockfile

# 复制源代码
COPY . .

# 构建
RUN pnpm build

# 运行阶段 - 使用 nginx
FROM nginx:alpine

# 复制 nginx 配置
COPY nginx.conf /etc/nginx/conf.d/default.conf

# 从构建阶段复制构建产物
COPY --from=builder /app/dist /usr/share/nginx/html

# 暴露端口
EXPOSE 80

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=5s --retries=3 \
    CMD curl -f http://localhost/ || exit 1

CMD ["nginx", "-g", "daemon off;"]