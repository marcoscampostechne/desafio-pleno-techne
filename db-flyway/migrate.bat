@echo off
setlocal EnableExtensions EnableDelayedExpansion

set "ROOT_DIR=%~dp0"
cd /d "%ROOT_DIR%"

where docker >nul 2>&1
if errorlevel 1 (
  echo Erro: Docker nao encontrado no PATH.
  exit /b 1
)

docker compose version >nul 2>&1
if errorlevel 1 (
  set "COMPOSE_CMD=docker-compose"
) else (
  set "COMPOSE_CMD=docker compose"
)

if exist "%ROOT_DIR%..\docker-compose.yml" (
  set "COMPOSE_DIR=%ROOT_DIR%.."
  set "COMPOSE_FILE=-f docker-compose.yml"
) else (
  set "COMPOSE_DIR=%ROOT_DIR%"
  set "COMPOSE_FILE="
)

echo ==^> Subindo MySQL com Docker Compose...
pushd "%COMPOSE_DIR%"
%COMPOSE_CMD% %COMPOSE_FILE% up -d mysql
if errorlevel 1 (
  popd
  echo Erro ao subir o MySQL.
  exit /b 1
)
popd

echo ==^> Aguardando MySQL ficar healthy...
set /a ELAPSED=0
if not defined TIMEOUT_SECONDS set TIMEOUT_SECONDS=120

:wait_mysql
for /f "usebackq delims=" %%S in (`docker inspect --format="{{.State.Health.Status}}" db-flyway-mysql 2^>nul`) do set "STATUS=%%S"

if /i "%STATUS%"=="healthy" (
  echo ==^> MySQL pronto ^(%STATUS%^).
  goto migrate
)

if !ELAPSED! GEQ !TIMEOUT_SECONDS! (
  echo Erro: MySQL nao ficou healthy em !TIMEOUT_SECONDS!s ^(status atual: %STATUS%^).
  exit /b 1
)

timeout /t 2 /nobreak >nul
set /a ELAPSED+=2
echo     aguardando... ^(!ELAPSED!s / !TIMEOUT_SECONDS!s^) status=%STATUS%
goto wait_mysql

:migrate
echo ==^> Executando migracoes Flyway...
call "%ROOT_DIR%mvnw.cmd" -q flyway:migrate
if errorlevel 1 (
  echo Erro ao executar as migracoes Flyway.
  exit /b 1
)

echo ==^> Migracao concluida com sucesso.
exit /b 0
