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
@rem SPDX-License-Identifier: Apache-2.0
@rem

@if "%DEBUG%"=="" @echo off
@rem ##########################################################################
@rem
@rem  management-service startup script for Windows
@rem
@rem ##########################################################################

@rem Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
@rem This is normally unused
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%..

@rem Resolve any "." and ".." in APP_HOME to make it shorter.
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

@rem Add default JVM options here. You can also use JAVA_OPTS and MANAGEMENT_SERVICE_OPTS to pass JVM options to this script.
set DEFAULT_JVM_OPTS=

@rem Find java.exe
if defined JAVA_HOME goto findJavaFromJavaHome

set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if %ERRORLEVEL% equ 0 goto execute

echo. 1>&2
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH. 1>&2
echo. 1>&2
echo Please set the JAVA_HOME variable in your environment to match the 1>&2
echo location of your Java installation. 1>&2

goto fail

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%/bin/java.exe

if exist "%JAVA_EXE%" goto execute

echo. 1>&2
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME% 1>&2
echo. 1>&2
echo Please set the JAVA_HOME variable in your environment to match the 1>&2
echo location of your Java installation. 1>&2

goto fail

:execute
@rem Setup the command line

set CLASSPATH=%APP_HOME%\lib\management-service-1.0-SNAPSHOT.jar;%APP_HOME%\lib\jersey-container-jdk-http-3.1.10.jar;%APP_HOME%\lib\jersey-server-3.1.10.jar;%APP_HOME%\lib\jersey-client-3.1.10.jar;%APP_HOME%\lib\jersey-hk2-3.1.10.jar;%APP_HOME%\lib\jersey-media-json-jackson-3.1.10.jar;%APP_HOME%\lib\jersey-media-jaxb-3.1.10.jar;%APP_HOME%\lib\jersey-common-3.1.10.jar;%APP_HOME%\lib\jersey-entity-filtering-3.1.10.jar;%APP_HOME%\lib\jakarta.ws.rs-api-3.1.0.jar;%APP_HOME%\lib\swagger-jaxrs2-jakarta-2.2.8.jar;%APP_HOME%\lib\swagger-integration-jakarta-2.2.8.jar;%APP_HOME%\lib\swagger-core-jakarta-2.2.8.jar;%APP_HOME%\lib\swagger-models-jakarta-2.2.8.jar;%APP_HOME%\lib\swagger-integration-2.2.8.jar;%APP_HOME%\lib\swagger-core-2.2.8.jar;%APP_HOME%\lib\swagger-models-2.2.8.jar;%APP_HOME%\lib\jackson-datatype-jsr310-2.18.0.jar;%APP_HOME%\lib\jackson-annotations-2.18.0.jar;%APP_HOME%\lib\jackson-dataformat-yaml-2.18.0.jar;%APP_HOME%\lib\jackson-jakarta-rs-json-provider-2.18.0.jar;%APP_HOME%\lib\jackson-jakarta-rs-base-2.18.0.jar;%APP_HOME%\lib\jackson-core-2.18.0.jar;%APP_HOME%\lib\jackson-module-jakarta-xmlbind-annotations-2.18.0.jar;%APP_HOME%\lib\jackson-databind-2.18.0.jar;%APP_HOME%\lib\jakarta.servlet-api-6.0.0.jar;%APP_HOME%\lib\jaxb-runtime-4.0.5.jar;%APP_HOME%\lib\jaxb-core-4.0.5.jar;%APP_HOME%\lib\jakarta.xml.bind-api-4.0.2.jar;%APP_HOME%\lib\hk2-locator-3.0.6.jar;%APP_HOME%\lib\javassist-3.30.2-GA.jar;%APP_HOME%\lib\jakarta.inject-api-2.0.1.jar;%APP_HOME%\lib\osgi-resource-locator-1.0.3.jar;%APP_HOME%\lib\angus-activation-2.0.2.jar;%APP_HOME%\lib\jakarta.activation-api-2.1.3.jar;%APP_HOME%\lib\classgraph-4.8.150.jar;%APP_HOME%\lib\swagger-annotations-jakarta-2.2.8.jar;%APP_HOME%\lib\snakeyaml-2.2.jar;%APP_HOME%\lib\jakarta.annotation-api-2.1.1.jar;%APP_HOME%\lib\jakarta.validation-api-3.0.2.jar;%APP_HOME%\lib\hk2-api-3.0.6.jar;%APP_HOME%\lib\aopalliance-repackaged-3.0.6.jar;%APP_HOME%\lib\hk2-utils-3.0.6.jar;%APP_HOME%\lib\txw2-4.0.5.jar;%APP_HOME%\lib\istack-commons-runtime-4.1.2.jar;%APP_HOME%\lib\commons-lang3-3.12.0.jar;%APP_HOME%\lib\slf4j-api-1.7.35.jar;%APP_HOME%\lib\swagger-annotations-2.2.8.jar


@rem Execute management-service
"%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %MANAGEMENT_SERVICE_OPTS%  -classpath "%CLASSPATH%" de.uniba.dsg.jaxrs.ManagementServer %*

:end
@rem End local scope for the variables with windows NT shell
if %ERRORLEVEL% equ 0 goto mainEnd

:fail
rem Set variable MANAGEMENT_SERVICE_EXIT_CONSOLE if you need the _script_ return code instead of
rem the _cmd.exe /c_ return code!
set EXIT_CODE=%ERRORLEVEL%
if %EXIT_CODE% equ 0 set EXIT_CODE=1
if not ""=="%MANAGEMENT_SERVICE_EXIT_CONSOLE%" exit %EXIT_CODE%
exit /b %EXIT_CODE%

:mainEnd
if "%OS%"=="Windows_NT" endlocal

:omega
