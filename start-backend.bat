@echo off
REM 启动后端脚本 - Windows 版

cd /d "%~dp0"

REM 加载 .env 文件
if exist ".env" (
    for /F "usebackq tokens=1,* delims==" %%A in (".env") do (
        REM 跳过注释和空行
        echo %%A | findstr /b "#" >nul || (
            if not "%%A"=="" set "%%A=%%B"
        )
    )
    echo ✅ 已加载 .env 配置
) else (
    echo ⚠️  未找到 .env 文件
)

cd backend
mvn spring-boot:run
