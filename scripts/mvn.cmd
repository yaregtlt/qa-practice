@echo off
setlocal
set "JAVA_HOME=F:\IntelliJ_IDEA\jdk-17.0.12"
set "MAVEN_HOME=F:\IntelliJ_IDEA\plugins\maven\lib\maven3"
set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%"
set "MAVEN_OPTS=-Dfile.encoding=UTF-8"
call "%MAVEN_HOME%\bin\mvn.cmd" %*
