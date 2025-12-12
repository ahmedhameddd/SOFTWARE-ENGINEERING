@echo off
set JAVA_HOME=C:\JAVA\jdk-17.0.15+6
set PATH=%JAVA_HOME%\bin;%PATH%

"%JAVA_HOME%\bin\java" -jar Coco.jar Tasks.atg -frames frm -o src
"%JAVA_HOME%\bin\javac.exe" -Xlint:-removal -d cls src\Parser.java src\Scanner.java src\Tasks.java
jar cfmv Tasks.jar Tasks.mf -C cls .
pause
