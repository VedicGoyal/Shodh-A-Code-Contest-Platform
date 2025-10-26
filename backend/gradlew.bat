@ECHO OFF
SETLOCAL
SET DIR=%~dp0

IF NOT "%JAVA_HOME%"=="" (
  SET "JAVA_CMD=%JAVA_HOME%\bin\java"
) ELSE (
  SET "JAVA_CMD=java"
)

"%JAVA_CMD%" -cp "%DIR%gradle\wrapper\gradle-wrapper.jar" com.shodh.wrapper.WrapperMain %*
