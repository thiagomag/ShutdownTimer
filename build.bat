@echo off
echo --- Script para Gerar o JAR Executavel (Fat JAR) ---
echo.

:: --- Variaveis de Configuracao ---
set ARTIFACT_ID=ShutdownTimer
set VERSION=1.0-SNAPSHOT
set FINAL_JAR_NAME=%ARTIFACT_ID%-%VERSION%.jar
set DEST_FOLDER=ShutdownTimer

:: --- Verificacao de Ambiente ---
echo --- Verificando o ambiente...
if not defined JAVA_HOME (
    echo ERRO: A variavel de ambiente JAVA_HOME nao esta configurada.
    goto :eof
)
echo JAVA_HOME: %JAVA_HOME%
echo.

:: --- Passo 1: Limpar e Gerar o Fat JAR com o Maven ---
echo --- Gerando o Fat JAR...
call mvn clean package
if errorlevel 1 (
    echo.
    echo ERRO: Ocorreu um problema ao gerar o JAR com o Maven.
    goto :error
)
echo Build do Maven concluido com sucesso.
echo.

:: --- Passo 2: Criar a pasta de destino e copiar o JAR ---
echo --- Copiando o JAR final para a pasta '%DEST_FOLDER%'...

:: Cria a pasta de destino se ela nao existir
if not exist "%DEST_FOLDER%" (
    mkdir "%DEST_FOLDER%"
)

if exist "target\%FINAL_JAR_NAME%" (
    :: Copia o JAR para a pasta de destino
    copy "target\%FINAL_JAR_NAME%" "%DEST_FOLDER%\"
    echo.
    echo ------------------------------------------------------------------
    echo SUCESSO!
    echo.
    echo O ficheiro executavel '%FINAL_JAR_NAME%' foi gerado e copiado
    echo para a pasta '%DEST_FOLDER%'.
    echo.
    echo Para executar a sua aplicacao, use estes comandos:
    echo cd %DEST_FOLDER%
    echo java -jar %FINAL_JAR_NAME%
    echo ------------------------------------------------------------------
) else (
    echo.
    echo ERRO: Nao foi possivel encontrar o JAR gerado em 'target\%FINAL_JAR_NAME%'.
)
goto :eof

:error
echo A compilacao falhou. Verifique os erros acima.

:eof
pause