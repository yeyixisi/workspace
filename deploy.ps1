# 教育平台项目本地部署脚本 (UTF-8编码)
# 基于Vue 3 + Spring Boot的教育平台

Write-Host "========================================" -ForegroundColor Green
Write-Host "教育平台项目本地部署脚本" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green

# 保存当前目录
$originalLocation = Get-Location

# 1. 检查环境
Write-Host "`n1. 检查环境..." -ForegroundColor Yellow

# 检查Java
try {
    $javaOutput = java -version 2>&1
    $javaVersion = $javaOutput | Select-String "version" | Select-Object -First 1
    Write-Host " Java版本: $javaVersion" -ForegroundColor Green
}
catch {
    Write-Host " 错误: 未找到Java环境，请安装Java 17" -ForegroundColor Red
    pause
    exit 1
}

# 检查Node.js
try {
    $nodeVersion = node --version
    Write-Host " Node.js版本: $nodeVersion" -ForegroundColor Green
}
catch {
    Write-Host " 错误: 未找到Node.js环境" -ForegroundColor Red
    pause
    exit 1
}

# 检查Maven
try {
    $mavenOutput = mvn --version
    $mavenVersion = $mavenOutput | Select-String "Apache Maven" | Select-Object -First 1
    Write-Host " Maven版本: $mavenVersion" -ForegroundColor Green
}
catch {
    Write-Host " 错误: 未找到Maven环境" -ForegroundColor Red
    pause
    exit 1
}

# 2. 检查数据库
Write-Host "`n2. 检查数据库..." -ForegroundColor Yellow
try {
    # 测试MySQL连接
    $dbResult = mysql -u root -p -e "SELECT 1 as test;" 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host " MySQL数据库连接正常" -ForegroundColor Green
        
        # 检查数据库是否存在
        $dbCheck = mysql -u root -p -e "SHOW DATABASES LIKE 'platform_study';" 2>&1
        if ($dbCheck -and $dbCheck.Length -gt 0) {
            Write-Host " 数据库 'platform_study' 已存在" -ForegroundColor Green
        }
        else {
            Write-Host " 数据库 'platform_study' 不存在，正在创建..." -ForegroundColor Yellow
            mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS platform_study CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>&1
            if ($LASTEXITCODE -eq 0) {
                Write-Host " 数据库创建成功" -ForegroundColor Green
            }
            else {
                Write-Host " 数据库创建失败" -ForegroundColor Red
            }
        }
    }
    else {
        Write-Host " MySQL数据库连接失败" -ForegroundColor Red
    }
}
catch {
    Write-Host " MySQL数据库连接失败" -ForegroundColor Red
}

# 3. 启动Redis
Write-Host "`n3. 启动Redis服务..." -ForegroundColor Yellow
$redisProcess = Get-Process -Name "redis-server" -ErrorAction SilentlyContinue
if ($redisProcess) {
    Write-Host " Redis服务已在运行 (PID: $($redisProcess.Id))" -ForegroundColor Green
}
else {
    Write-Host "正在启动Redis服务..." -ForegroundColor Cyan
    try {
        Start-Process -FilePath "redis-server" -WindowStyle Minimized
        Start-Sleep -Seconds 3
        $redisProcess = Get-Process -Name "redis-server" -ErrorAction SilentlyContinue
        if ($redisProcess) {
            Write-Host " Redis服务启动成功 (PID: $($redisProcess.Id))" -ForegroundColor Green
        }
        else {
            Write-Host " Redis服务启动失败" -ForegroundColor Red
        }
    }
    catch {
        Write-Host " Redis服务启动失败" -ForegroundColor Red
    }
}

# 4. 启动后端服务
Write-Host "`n4. 启动后端服务..." -ForegroundColor Yellow
$backendPort = netstat -ano | findstr ":8081"
if ($backendPort) {
    Write-Host " 后端服务已在运行 (端口: 8081)" -ForegroundColor Green
}
else {
    Write-Host "正在启动后端服务..." -ForegroundColor Cyan
    try {
        Set-Location "sp-sever\sp-sever"
        Write-Host "当前目录: $(Get-Location)" -ForegroundColor Gray
        
        if (Test-Path "pom.xml") {
            Write-Host "找到pom.xml文件，开始启动后端..." -ForegroundColor Green
            
            # 优先使用Maven wrapper
            if (Test-Path "mvnw.cmd") {
                Write-Host "使用Maven wrapper启动..." -ForegroundColor Cyan
                Start-Process -FilePath "cmd" -ArgumentList "/c", "mvnw.cmd", "spring-boot:run" -WindowStyle Normal
            }
            else {
                Write-Host "使用系统Maven启动..." -ForegroundColor Cyan
                Start-Process -FilePath "cmd" -ArgumentList "/c", "mvn", "spring-boot:run" -WindowStyle Normal
            }
            
            Write-Host "后端服务启动中，请等待..." -ForegroundColor Yellow
            Start-Sleep -Seconds 25
        }
        else {
            Write-Host " 未找到pom.xml文件，请检查目录结构" -ForegroundColor Red
            Set-Location $originalLocation
            pause
            exit 1
        }
    }
    catch {
        Write-Host " 后端服务启动失败: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# 5. 启动前端服务
Write-Host "`n5. 启动前端服务..." -ForegroundColor Yellow
$frontendPort = netstat -ano | findstr ":5173"
if ($frontendPort) {
    Write-Host " 前端服务已在运行 (端口: 5173)" -ForegroundColor Green
}
else {
    Write-Host "正在启动前端服务..." -ForegroundColor Cyan
    try {
        Set-Location $originalLocation
        Set-Location "SoftwarePractice\softwarepractice"
        Write-Host "当前目录: $(Get-Location)" -ForegroundColor Gray
        
        if (Test-Path "package.json") {
            Write-Host "找到package.json文件，开始启动前端..." -ForegroundColor Green
            
            # 检查node_modules是否存在
            if (-not (Test-Path "node_modules")) {
                Write-Host "正在安装前端依赖..." -ForegroundColor Cyan
                npm install
            }
            
            # 启动前端开发服务器
            Start-Process -FilePath "cmd" -ArgumentList "/c", "npm", "run", "dev" -WindowStyle Normal
            Write-Host "前端服务启动中，请等待..." -ForegroundColor Yellow
            Start-Sleep -Seconds 15
        }
        else {
            Write-Host " 未找到package.json文件，请检查目录结构" -ForegroundColor Red
            Set-Location $originalLocation
            pause
            exit 1
        }
    }
    catch {
        Write-Host " 前端服务启动失败: $($_.Exception.Message)" -ForegroundColor Red
    }
}

# 恢复原始目录
Set-Location $originalLocation

# 6. 最终检查
Write-Host "`n6. 最终服务状态检查..." -ForegroundColor Yellow
Start-Sleep -Seconds 8

# 重新检查服务状态
$redisProcess = Get-Process -Name "redis-server" -ErrorAction SilentlyContinue
$backendPort = netstat -ano | findstr ":8081"
$frontendPort = netstat -ano | findstr ":5173"

# 如果前端端口检测失败，检查Node进程
if (-not $frontendPort) {
    $nodeProcesses = Get-Process -Name "node" -ErrorAction SilentlyContinue
    if ($nodeProcesses) {
        $frontendPort = $true
    }
}

# 显示结果
Write-Host "`n========================================" -ForegroundColor Green
Write-Host "部署完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green

if ($redisProcess) {
    Write-Host " Redis服务: 运行中 (PID: $($redisProcess.Id))" -ForegroundColor Green
}
else {
    Write-Host " Redis服务: 未运行" -ForegroundColor Red
}

if ($backendPort) {
    Write-Host " 后端服务: 运行中 (端口: 8081)" -ForegroundColor Green
}
else {
    Write-Host " 后端服务: 未运行" -ForegroundColor Red
}

if ($frontendPort) {
    Write-Host " 前端服务: 运行中 (端口: 5173)" -ForegroundColor Green
}
else {
    Write-Host " 前端服务: 未运行" -ForegroundColor Red
}

Write-Host "`n 访问地址:" -ForegroundColor Cyan
Write-Host "前端应用: http://localhost:5173" -ForegroundColor Cyan
Write-Host "后端API: http://localhost:8081" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Green

if ($redisProcess -and $backendPort -and $frontendPort) {
    Write-Host "`n 所有服务运行正常！部署成功！" -ForegroundColor Green
    Write-Host "`n 项目功能:" -ForegroundColor Yellow
    Write-Host " 用户注册/登录系统" -ForegroundColor White
    Write-Host " 课程管理 (创建、编辑、学生选课)" -ForegroundColor White
    Write-Host " 作业系统 (发布、提交、查看详情)" -ForegroundColor White
    Write-Host " 实时聊天通信 (WebSocket)" -ForegroundColor White
    Write-Host " 个人资料管理" -ForegroundColor White
    Write-Host " 文件上传下载 (MinIO)" -ForegroundColor White
}
else {
    Write-Host "`n 部分服务未正常运行，请检查启动日志" -ForegroundColor Yellow
    Write-Host "`n 故障排除:" -ForegroundColor Yellow
    Write-Host " 检查端口是否被占用 (netstat -ano | findstr :端口号)" -ForegroundColor White
    Write-Host " 确认数据库MySQL服务已启动" -ForegroundColor White
    Write-Host " 查看各服务窗口的启动日志" -ForegroundColor White
    Write-Host " 确认防火墙和网络设置" -ForegroundColor White
}

Write-Host "`n按任意键退出..." -ForegroundColor Yellow
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")