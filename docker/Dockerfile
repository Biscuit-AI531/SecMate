# 1. 使用轻量级 Node.js 基础镜像
FROM node:20-slim

# 2. 创建非root用户以提高安全性 (防止AI执行破坏性系统命令)
RUN useradd -m -u 1001 claude

# 3. 安装系统依赖
# Git用于代码操作，Python/pip用于部分需要调用脚本的Skills
RUN apt-get update && apt-get install -y \
    python3 python3-pip git curl \
    && rm -rf /var/lib/apt/lists/*

# 4. 全局安装 Claude Code CLI
RUN npm install -g @anthropic-ai/claude-code

# 5. 在 /app 目录安装 express
RUN mkdir -p /app && npm install express --prefix /app && \
    chown -R claude:claude /app

# 6. 预创建 Skills 目录和工作区
RUN mkdir -p /app/.claude/skills /app/workspace && \
    chown -R claude:claude /app/workspace

# 7. 复制 API 服务文件（在切换用户之前）
COPY claude-api-server.js /app/
RUN chown claude:claude /app/claude-api-server.js

# 7. 设置工作目录
WORKDIR /workspace

# 8. 切换到非root用户
USER claude

# 9. 暴露端口
EXPOSE 8080

# 9. 启动API服务
CMD ["sh", "-c", "echo $ANTHROPIC_AUTH_TOKEN > /home/claude/.anthropic-api-key && node /app/claude-api-server.js"]
