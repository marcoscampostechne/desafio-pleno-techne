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

set "MYSQL_CONTAINER=db-flyway-mysql"
set "DB_READY=0"

echo ==^> Verificando se o banco ja foi criado...

docker inspect %MYSQL_CONTAINER% >nul 2>&1
if errorlevel 1 goto run_migrate

for /f "usebackq delims=" %%S in (`docker inspect --format="{{.State.Health.Status}}" %MYSQL_CONTAINER% 2^>nul`) do set "STATUS=%%S"
if /i not "%STATUS%"=="healthy" goto run_migrate

for /f "usebackq delims=" %%C in (`docker exec %MYSQL_CONTAINER% mysql -uroot -proot -N -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='ms_backend' AND table_name='flyway_schema_history';" 2^>nul`) do set "TABLE_COUNT=%%C"

if not defined TABLE_COUNT set "TABLE_COUNT=0"
if "%TABLE_COUNT%"=="0" goto run_migrate

set "DB_READY=1"
echo ==^> Banco ja migrado. Pulando migrate.
goto ensure_mysql

:run_migrate
echo ==^> Banco nao encontrado ou incompleto. Executando migrate...
call "%ROOT_DIR%db-flyway\migrate.bat"
if errorlevel 1 (
  echo Erro ao executar migrate.bat
  exit /b 1
)
goto start_apps

:ensure_mysql
set "MYSQL_RUNNING=0"
docker inspect %MYSQL_CONTAINER% >nul 2>&1
if not errorlevel 1 (
  for /f "usebackq delims=" %%R in (`docker inspect --format="{{.State.Running}}" %MYSQL_CONTAINER% 2^>nul`) do set "RUNNING=%%R"
  if /i "!RUNNING!"=="true" set "MYSQL_RUNNING=1"
)

if "!MYSQL_RUNNING!"=="1" (
  for /f "usebackq delims=" %%S in (`docker inspect --format="{{.State.Health.Status}}" %MYSQL_CONTAINER% 2^>nul`) do set "STATUS=%%S"
  if /i "!STATUS!"=="healthy" (
    echo ==^> MySQL ja esta rodando ^(healthy^). Pulando.
    goto start_apps
  )
  echo ==^> MySQL ja esta rodando. Aguardando ficar healthy...
  goto wait_mysql
)

echo ==^> Garantindo MySQL no ar...
%COMPOSE_CMD% -f "%ROOT_DIR%docker-compose.yml" up -d mysql
if errorlevel 1 (
  echo Erro ao subir o MySQL.
  exit /b 1
)

:wait_mysql
set /a ELAPSED=0
set /a TIMEOUT_SECONDS=120

:wait_mysql_loop
for /f "usebackq delims=" %%S in (`docker inspect --format="{{.State.Health.Status}}" %MYSQL_CONTAINER% 2^>nul`) do set "STATUS=%%S"
if /i "!STATUS!"=="healthy" (
  echo ==^> MySQL healthy.
  goto start_apps
)
if !ELAPSED! GEQ !TIMEOUT_SECONDS! (
  echo Erro: MySQL nao ficou healthy em !TIMEOUT_SECONDS!s.
  exit /b 1
)
timeout /t 2 /nobreak >nul
set /a ELAPSED+=2
echo     aguardando MySQL... ^(!ELAPSED!s / !TIMEOUT_SECONDS!s^)
goto wait_mysql_loop

:start_apps
echo ==^> Iniciando ms-backend ^(Spring Boot^)...
start "ms-backend" /D "%ROOT_DIR%ms-backend" cmd /k mvnw.cmd spring-boot:run

set "NODE_VERSION=20.19.0"
if exist "%ROOT_DIR%pg-front\.nvmrc" (
  set /p NODE_VERSION=<"%ROOT_DIR%pg-front\.nvmrc"
)

where nvm >nul 2>&1
if not errorlevel 1 (
  echo ==^> Ativando Node.js %NODE_VERSION% via nvm...
  call nvm use %NODE_VERSION%
  if errorlevel 1 (
    echo Erro: nao foi possivel ativar Node.js %NODE_VERSION% via nvm.
    echo Instale com: nvm install %NODE_VERSION%
    exit /b 1
  )
)

where node >nul 2>&1
if errorlevel 1 (
  echo Erro: Node.js nao encontrado no PATH.
  echo Instale Node.js %NODE_VERSION% ^(ex.: nvm install %NODE_VERSION%^).
  exit /b 1
)

for /f "usebackq delims=" %%V in (`node -p "process.versions.node"`) do set "CURRENT_NODE=%%V"
if /i not "!CURRENT_NODE!"=="%NODE_VERSION%" (
  echo Erro: pg-front requer Node.js %NODE_VERSION%. Detectado: v!CURRENT_NODE!
  echo Com nvm: nvm install %NODE_VERSION% ^&^& nvm use %NODE_VERSION%
  exit /b 1
)
echo ==^> Node.js v!CURRENT_NODE!

if not exist "%ROOT_DIR%pg-front\node_modules\" (
  echo ==^> Instalando dependencias do frontend ^(npm install^)...
  pushd "%ROOT_DIR%pg-front"
  call npm install
  if errorlevel 1 (
    popd
    echo Erro no npm install.
    exit /b 1
  )
  popd
)

echo ==^> Iniciando pg-front ^(Angular^)...
where nvm >nul 2>&1
if not errorlevel 1 (
  start "pg-front" /D "%ROOT_DIR%pg-front" cmd /k "nvm use %NODE_VERSION% && npm start -- --host 0.0.0.0 --port 4200"
) else (
  start "pg-front" /D "%ROOT_DIR%pg-front" cmd /k npm start -- --host 0.0.0.0 --port 4200
)

echo.
echo ==^> Ambiente local em execucao:
echo     MySQL:     localhost:3306 ^(db: ms_backend^)
echo     Backend:   http://localhost:8060
echo     Frontend:  http://localhost:4200
echo     Swagger:   http://localhost:8060/swagger-ui.html
echo.
echo Backend e frontend foram abertos em janelas separadas.
echo Feche essas janelas para encerrar os processos.
exit /b 0
