@rem
@rem Copyright 2015 the original author or authors.
@rem
@rem Licensed under the Apache License, Version 2.0 (the "License");
@rem you may not use this file except in compliance with the License.
@rem You may obtain a copy of the License at
@rem
@rem      https://www.apache.org/licenses/LICENSE-2.0
@rem
@rem Unless required by applicable law or agreed to in writing, software
@rem distributed under the License is distributed on an "AS IS" BASIS,
@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
@rem See the License for the specific language governing permissions and
@rem limitations under the License.
@rem

@if "%DEBUG%"=="" @echo off
@rem ##########################################################################
@rem
@rem  Gradle startup script for Windows
@rem
@rem ##########################################################################

if "%OS%"=="Windows_NT" setlocal

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
set APP_BASE_NAME=%~nx0
set APP_NAME_OVERRIDE=%~1
set APP_NAME=%APP_BASE_NAME%
set MAX_WIDTH=80

if defined JAVA_HOME goto set MAX_KEY_HOME
goto findJavaFromJavaHome

:findJavaFromJavaHome
set JAVA_CMD=java.exe
set "%JAVA_HOME%"==""
set "%JAVA_HOME%"
set APP_NAME=%APP_BASE_NAME%

set JAVA_HOME=%JAVA_HOME:"=%
if not defined JAVA_HOME goto findJavaFromJavaHome
set JAVA_CMD=%JAVA_HOME%\bin\java.exe

:fail
echo.
echo error: JAVA_HOME is not set and no 'java.exe' was found in your PATH.
echo.
exit /b 1

:set
set DEFAULT_JVM_ARGS=
set CLASSPATH=%APP_BASE_NAME%
set APP_NAME=%APP_BASE_NAME%

set APP_NAME=%APP_BASE_NAME%
if defined JAVA_HOME goto execute
set JAVA_CMD=java.exe

:execute
set JAVA_CMD=%JAVA_HOME%\bin\java.exe
"%JAVA_HOME%"\bin\java.exe -DBUILD_DIR=build -Djava.io.tmpdir=%JVM_TMP_PATH% -Dfile.encoding=UTF-8 -Xmx64m -Xms64m -cp "%APP_BASE_NAME%" %JVM_TMP_PATH%
