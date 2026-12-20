# Claude Code Sunburst 生图 Skill（Windows）

1. 将这个压缩包中 `.claude` 文件夹解压到你的 NeoForge/其他项目根目录。显示隐藏文件夹后应有：`.claude/skills/generate-image/SKILL.md`。
2. 在 IntelliJ IDEA 的 PowerShell 终端运行 `py -m pip install requests`。
3. 在准备启动 Claude Code 的同一个 PowerShell 中配置：

```powershell
$env:IMAGE_API_BASE = "https://your-provider.example/v1"
$env:IMAGE_API_MODEL = "gpt-image-2.6-sunburst"
$secret = Read-Host "输入图片 API Key" -AsSecureString
$env:IMAGE_API_KEY = [System.Net.NetworkCredential]::new("", $secret).Password
```

4. 测试：

```powershell
py .claude/skills/generate-image/scripts/image_api.py --prompt "pixel-art blue crystal sword, transparent background" --background transparent --output art/generated/test.png
```

5. 启动 `claude`，使用 `/generate-image` 或自然语言请求让它生成/编辑图片。

说明：脚本支持同步 Base64、图片 URL，以及通过 `/images/jobs/{id}` 轮询的部分异步中转站。如果中转站的字段或轮询路由不同，需按照其文档调整。`gpt-image-2.6-sunburst` 是官方模型 ID；若服务商使用别名，请覆盖 `IMAGE_API_MODEL`。
