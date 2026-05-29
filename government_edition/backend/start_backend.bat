@echo off
cd /d D:\ProjectSpace\LawyerAssistant\government_edition\backend
echo Cleaning...
call mvn clean -q
echo.
echo Compiling (skipping tests and checks)...
call mvn compile -DskipTests -Dcheckstyle.skip=true -Dspotbugs.skip=true -Dmaven.javadoc.skip=true -Dlicense.skip=true 2>compile.log
if errorlevel 1 (
    echo Compilation had errors, but attempting to run anyway...
    type compile.log | findstr /C:"ERROR" | more
)
echo.
echo Starting Spring Boot...
call mvn spring-boot:run -DskipTests -Dcheckstyle.skip=true -Dspotbugs.skip=true
