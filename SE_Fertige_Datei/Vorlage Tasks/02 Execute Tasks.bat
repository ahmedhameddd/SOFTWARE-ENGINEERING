@echo off
set JAVA_HOME=C:\JAVA\jdk-17.0.15+6
set PATH=%JAVA_HOME%\bin;%PATH%

"%JAVA_HOME%\bin\java" -jar Tasks.jar ./MyTasks.txt
pause
