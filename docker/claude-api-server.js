const express = require('/app/node_modules/express');
const { exec } = require('child_process');
const path = require('path');

const app = express();

// 中间件
app.use(express.json({ limit: '10mb' }));

// 健康检查
app.get('/health', (req, res) => {
    res.json({ status: 'ok', service: 'Claude API Server' });
});

// Claude API 接口
app.post('/api/claude', (req, res) => {
    const { prompt } = req.body;

    if (!prompt) {
        return res.status(400).json({ error: 'prompt is required' });
    }

    console.log(`[${new Date().toISOString()}] Executing claude: ${prompt}`);

    // 使用 spawn 来处理 stdin 输入
    const { spawn } = require('child_process');
    const claudeProcess = spawn('claude', [], {
        cwd: '/workspace',
        stdio: ['pipe', 'pipe', 'pipe'],
        env: {
            ...process.env,
            CLAUDE_NO_INTERACTIVE: '1'
        }
    });

    let stdout = '';
    let stderr = '';

    claudeProcess.stdout.on('data', (data) => {
        stdout += data.toString();
    });

    claudeProcess.stderr.on('data', (data) => {
        stderr += data.toString();
    });

    // 设置超时
    const timeout = setTimeout(() => {
        claudeProcess.kill();
        res.status(500).json({
            error: '请求超时',
            exitCode: -1,
            timestamp: new Date().toISOString()
        });
    }, 300000);

    claudeProcess.on('close', (code) => {
        clearTimeout(timeout);

        console.log(`Claude process closed with code: ${code}`);
        console.log(`stdout: ${stdout}`);
        console.log(`stderr: ${stderr}`);

        if (code !== 0) {
            console.error('Claude execution error:', stderr);
            return res.status(500).json({
                error: stderr || '命令执行失败',
                exitCode: code,
                stdout: stdout,
                timestamp: new Date().toISOString()
            });
        }

        res.json({
            success: true,
            result: stdout,
            timestamp: new Date().toISOString()
        });
    });

    claudeProcess.on('error', (error) => {
        clearTimeout(timeout);
        console.error('Claude execution error:', error);
        res.status(500).json({
            error: error.message,
            exitCode: -1,
            timestamp: new Date().toISOString()
        });
    });

    // 写入 prompt 到 stdin
    claudeProcess.stdin.write(prompt + '\n');
    claudeProcess.stdin.end();
});

// 启动服务
const PORT = process.env.PORT || 8080;
app.listen(PORT, '0.0.0.0', () => {
    console.log(`Claude API Server listening on port ${PORT}`);
    console.log(`Health check: http://localhost:${PORT}/health`);
    console.log(`API endpoint: http://localhost:${PORT}/api/claude`);
});