param(
    [ValidateSet('start', 'stop', 'restart', 'status')]
    [string]$Action = 'start'
)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$runtimeDir = Join-Path $repoRoot '.runtime'
$secretPath = Join-Path $runtimeDir 'local-secrets.json'
$statePath = Join-Path $runtimeDir 'dev-processes.json'
$markerPath = Join-Path $runtimeDir 'workspace-id.txt'

function Get-ListenerPid([int]$Port) {
    foreach ($line in @(netstat -ano -p tcp)) {
        if ($line -match "^\s*TCP\s+\S+:$Port\s+\S+\s+LISTENING\s+(\d+)\s*$") {
            return [int]$Matches[1]
        }
    }
    return $null
}

function Get-ProcessLabel([int]$ProcessId) {
    $process = Get-Process -Id $ProcessId -ErrorAction SilentlyContinue
    if ($process) { return "$($process.ProcessName) (PID $ProcessId)" }
    return "PID $ProcessId"
}

function Test-WebApp([int]$Port, [string]$Marker, [string]$Path = '/') {
    try {
        $response = Invoke-WebRequest -Uri "http://127.0.0.1:$Port$Path" -UseBasicParsing -TimeoutSec 3
        $content = [System.Text.Encoding]::UTF8.GetString($response.RawContentStream.ToArray())
        return $response.StatusCode -eq 200 -and $content.Contains($Marker)
    } catch {
        return $false
    }
}

function Test-ViteApp([int]$Port, [string]$Title, [string]$LayoutPath) {
    if (-not (Test-WebApp $Port $Title)) { return $false }
    try {
        $response = Invoke-WebRequest -Uri "http://127.0.0.1:$Port/src/router/routes.ts" -UseBasicParsing -TimeoutSec 3
        $content = [System.Text.Encoding]::UTF8.GetString($response.RawContentStream.ToArray())
        return $response.StatusCode -eq 200 -and $content.Contains($LayoutPath)
    } catch {
        return $false
    }
}

function Get-Secrets {
    if (-not (Test-Path $secretPath)) {
        throw "缺少 $secretPath。请先配置本机数据库和演示账号密钥。"
    }
    return Get-Content $secretPath -Raw | ConvertFrom-Json
}

function Test-ProjectDatabase($Secrets) {
    $mysql = (Get-Command mysql.exe -ErrorAction Stop).Source
    $previousPassword = $env:MYSQL_PWD
    try {
        $env:MYSQL_PWD = $Secrets.db
        $result = & $mysql --no-defaults --protocol=TCP --host=127.0.0.1 --port=3307 --user=dms_app --database=dormitory_management --batch --skip-column-names -e 'SELECT 1' 2>$null
        return $LASTEXITCODE -eq 0 -and $result -eq '1'
    } catch {
        return $false
    } finally {
        if ($null -eq $previousPassword) { Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue }
        else { $env:MYSQL_PWD = $previousPassword }
    }
}

function Wait-ForService([int]$Port, [scriptblock]$Check, [int]$Seconds, [string]$Name) {
    $deadline = (Get-Date).AddSeconds($Seconds)
    do {
        if (& $Check) { return }
        Start-Sleep -Milliseconds 500
    } while ((Get-Date) -lt $deadline)
    throw "$Name 未能在 $Seconds 秒内启动。请查看 .runtime 目录中的日志。"
}

function Wait-ForPortRelease([int]$Port) {
    $deadline = (Get-Date).AddSeconds(10)
    while ((Get-ListenerPid $Port) -and (Get-Date) -lt $deadline) {
        Start-Sleep -Milliseconds 250
    }
    if (Get-ListenerPid $Port) { throw "$Port 未能在 10 秒内释放。" }
}

function Get-MappedDrive {
    if (-not (Test-Path $markerPath)) {
        [guid]::NewGuid().ToString() | Set-Content -Path $markerPath -NoNewline
    }
    $marker = Get-Content $markerPath -Raw
    foreach ($letter in @('X', 'Y', 'Z', 'W')) {
        $drive = "${letter}:"
        $mappedMarker = "$drive\.runtime\workspace-id.txt"
        if (Test-Path $mappedMarker) {
            if ((Get-Content $mappedMarker -Raw) -eq $marker) { return $drive }
            continue
        }
        if (Test-Path "$drive\") { continue }
        & subst $drive $repoRoot | Out-Null
        if ($LASTEXITCODE -ne 0 -or -not (Test-Path $mappedMarker)) {
            throw "无法将项目目录映射到 $drive。MySQL 无法直接识别当前中文目录。"
        }
        return $drive
    }
    throw '没有可用的 X:/Y:/Z:/W: 盘符供本机开发服务使用。'
}

function Save-State($State) {
    $State | ConvertTo-Json -Depth 3 | Set-Content -Path $statePath -Encoding utf8
}

function Start-Project {
    $secrets = Get-Secrets
    $state = @{}
    $drive = Get-MappedDrive
    $state.drive = $drive

    $databasePid = Get-ListenerPid 3307
    if ($databasePid) {
        if (-not (Test-ProjectDatabase $secrets)) {
            throw "3307 被 $(Get-ProcessLabel $databasePid) 占用，且不是本项目数据库。请先处理该进程。"
        }
        Write-Host "数据库已运行，复用 3307 ($(Get-ProcessLabel $databasePid))。"
    } else {
        $mysqld = (Get-Command mysqld.exe -ErrorAction Stop).Source
        $arguments = @('--no-defaults', "--datadir=$drive\.runtime\mysql-data-local", '--port=3307', '--bind-address=127.0.0.1', '--skip-name-resolve', '--shared-memory', '--shared-memory-base-name=DMS_LOCAL', "--log-error=$drive\.runtime\mysql-local-error.log")
        $process = Start-Process -FilePath $mysqld -ArgumentList $arguments -WindowStyle Hidden -PassThru
        $state.mysql = $process.Id
        Save-State $state
        Wait-ForService 3307 { Test-ProjectDatabase $secrets } 25 '数据库'
        Write-Host "数据库已启动：3307 ($(Get-ProcessLabel (Get-ListenerPid 3307)))。"
    }

    $backendPid = Get-ListenerPid 8080
    if ($backendPid) {
        if (-not (Test-WebApp 8080 '高校宿舍管理系统 API' '/v3/api-docs')) {
            throw "8080 被 $(Get-ProcessLabel $backendPid) 占用，且不是本项目后端。请先处理该进程。"
        }
        Write-Host "后端已运行，复用 8080 ($(Get-ProcessLabel $backendPid))。"
    } else {
        $jar = "$drive\backend\target\dormitory-management-backend-0.1.0-SNAPSHOT.jar"
        if (-not (Test-Path $jar)) { throw "缺少 $jar，请先在 backend 目录执行 .\mvnw.cmd -DskipTests package。" }
        $java = (Get-Command java.exe -ErrorAction Stop).Source
        $backendEnvironment = @{
            DMS_DB_URL = 'jdbc:mysql://127.0.0.1:3307/dormitory_management?useUnicode=true&characterEncoding=utf8&connectionTimeZone=%2B08:00&forceConnectionTimeZoneToSession=true'
            DMS_DB_USERNAME = 'dms_app'
            DMS_DB_PASSWORD = $secrets.db
            DMS_JWT_SECRET = $secrets.jwt
            DMS_FILE_STORAGE_PATH = "$drive\.runtime\files"
            DMS_DEMO_DATA_ENABLED = 'true'
            DMS_DEMO_ADMIN_PASSWORD = $secrets.demo
            DMS_DEMO_MANAGER_PASSWORD = $secrets.demo
            DMS_DEMO_STUDENT_PASSWORD = $secrets.demo
        }
        $previousEnvironment = @{}
        try {
            foreach ($name in $backendEnvironment.Keys) {
                $previousEnvironment[$name] = [Environment]::GetEnvironmentVariable($name, 'Process')
                [Environment]::SetEnvironmentVariable($name, $backendEnvironment[$name], 'Process')
            }
            $process = Start-Process -FilePath $java -ArgumentList @('-jar', $jar) -WindowStyle Hidden -RedirectStandardOutput "$drive\.runtime\backend-stdout.log" -RedirectStandardError "$drive\.runtime\backend-stderr.log" -PassThru
        } finally {
            foreach ($name in $backendEnvironment.Keys) {
                [Environment]::SetEnvironmentVariable($name, $previousEnvironment[$name], 'Process')
            }
        }
        $state.backend = $process.Id
        Save-State $state
        Wait-ForService 8080 { Test-WebApp 8080 '高校宿舍管理系统 API' '/v3/api-docs' } 60 '后端'
        Write-Host "后端已启动：8080 ($(Get-ProcessLabel (Get-ListenerPid 8080)))。"
    }

    $node = (Get-Command node.exe -ErrorAction Stop).Source
    # Vite must use the real workspace path. A mapped drive causes its lazy imports
    # to point at /@fs/C:/... while the dev server root is X:/..., leaving a blank page.
    $vite = Join-Path $repoRoot 'frontend\node_modules\vite\bin\vite.js'
    if (-not (Test-Path $vite)) { throw '缺少前端依赖，请先在 frontend 目录执行 pnpm install。' }
    foreach ($app in @(@{ Name = 'student'; Label = '学生'; Port = 5173; Title = '哈基咪大学学生住宿服务'; Layout = '/src/layouts/StudentLayout.vue' }, @{ Name = 'admin'; Label = '管理'; Port = 5174; Title = '哈基咪大学宿舍管理系统'; Layout = '/src/layouts/AdminLayout.vue' })) {
        $port = $app.Port
        $listenerPid = Get-ListenerPid $port
        if ($listenerPid) {
            if (Test-ViteApp $port $app.Title $app.Layout) {
                Write-Host "$($app.Label)端已运行，复用 $port ($(Get-ProcessLabel $listenerPid))。"
                continue
            }
            if (-not (Test-WebApp $port $app.Title)) {
                throw "$port 被 $(Get-ProcessLabel $listenerPid) 占用，且不是本项目$($app.Label)端。请先处理该进程。"
            }
            Write-Warning "$($app.Label)端的页面组件路径异常，正在重新启动。"
            Stop-WebService $port $app.Title
        }
        $workdir = Join-Path $repoRoot "frontend\apps\$($app.Name)-web"
        $process = Start-Process -FilePath $node -ArgumentList @($vite, '--host', '0.0.0.0', '--port', [string]$port, '--strictPort') -WorkingDirectory $workdir -WindowStyle Hidden -RedirectStandardOutput "$drive\.runtime\$($app.Name)-stdout.log" -RedirectStandardError "$drive\.runtime\$($app.Name)-stderr.log" -PassThru
        $state[$app.Name] = $process.Id
        Save-State $state
        Wait-ForService $port { Test-ViteApp $port $app.Title $app.Layout } 25 "$($app.Label)端"
        Write-Host "$($app.Label)端已启动：$port ($(Get-ProcessLabel (Get-ListenerPid $port)))。"
    }

    Write-Host '项目已就绪：学生端 http://localhost:5173/，管理端 http://localhost:5174/，后端 http://localhost:8080/。'
}

function Stop-WebService([int]$Port, [string]$Marker, [string]$Path = '/') {
    $listenerPid = Get-ListenerPid $Port
    if (-not $listenerPid) { Write-Host "$Port 未运行。"; return }
    if (-not (Test-WebApp $Port $Marker $Path)) {
        Write-Warning "$Port 由其他服务 $(Get-ProcessLabel $listenerPid) 占用，未停止。"
        return
    }
    try {
        Stop-Process -Id $listenerPid -ErrorAction Stop
    } catch {
        & taskkill /PID $listenerPid /T /F 2>$null | Out-Null
        if ((Get-ListenerPid $Port) -eq $listenerPid) {
            throw "无法停止 $Port 上的 $(Get-ProcessLabel $listenerPid)。"
        }
    }
    Wait-ForPortRelease $Port
    Write-Host "已停止 $Port ($(Get-ProcessLabel $listenerPid))。"
}

function Stop-Project {
    Stop-WebService 5174 '哈基咪大学宿舍管理系统'
    Stop-WebService 5173 '哈基咪大学学生住宿服务'
    Stop-WebService 8080 '高校宿舍管理系统 API' '/v3/api-docs'
    $databasePid = Get-ListenerPid 3307
    if ($databasePid) {
        $secrets = Get-Secrets
        if (-not (Test-ProjectDatabase $secrets)) {
            Write-Warning "3307 由其他服务 $(Get-ProcessLabel $databasePid) 占用，未停止。"
        } else {
            $mysqladmin = (Get-Command mysqladmin.exe -ErrorAction Stop).Source
            $previousPassword = $env:MYSQL_PWD
            try {
                $env:MYSQL_PWD = $secrets.root
                try {
                    & $mysqladmin --no-defaults --protocol=MEMORY --shared-memory-base-name=DMS_LOCAL --user=root shutdown 2>$null
                    if ($LASTEXITCODE -ne 0) { Write-Warning '数据库未开放本项目的共享内存管理接口，已保留数据库进程。' }
                    else { Write-Host '数据库已正常关闭。' }
                } catch {
                    Write-Warning '数据库未开放本项目的共享内存管理接口，已保留数据库进程。'
                }
            } finally {
                if ($null -eq $previousPassword) { Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue }
                else { $env:MYSQL_PWD = $previousPassword }
            }
        }
    }
    if (Test-Path $statePath) { Remove-Item -LiteralPath $statePath }
}

function Show-Status {
    foreach ($service in @(@{ Name = '数据库'; Port = 3307 }, @{ Name = '后端'; Port = 8080 }, @{ Name = '学生端'; Port = 5173 }, @{ Name = '管理端'; Port = 5174 })) {
        $listenerPid = Get-ListenerPid $service.Port
        if ($listenerPid) { Write-Host "$($service.Name): $($service.Port) 正在监听 ($(Get-ProcessLabel $listenerPid))" }
        else { Write-Host "$($service.Name): $($service.Port) 未运行" }
    }
}

$lockPath = Join-Path $runtimeDir 'dev.lock'
$lock = $null
for ($attempt = 0; $attempt -lt 60 -and -not $lock; $attempt++) {
    try {
        $lock = [System.IO.File]::Open($lockPath, 'OpenOrCreate', 'ReadWrite', 'None')
    } catch [System.IO.IOException] {
        Start-Sleep -Milliseconds 500
    }
}
if (-not $lock) { throw '另一个项目启动或停止操作正在执行，请稍后重试。' }
try {
    switch ($Action) {
        'start' { Start-Project }
        'stop' { Stop-Project }
        'restart' { Stop-Project; Start-Project }
        'status' { Show-Status }
    }
} finally {
    $lock.Dispose()
}
