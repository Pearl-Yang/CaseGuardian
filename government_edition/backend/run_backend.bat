@echo off
cd /d D:\ProjectSpace\LawyerAssistant\government_edition\backend
echo ============ Cleaning and Compiling ============
call mvn clean compile -DskipTests -Dcheckstyle.skip=true -Dspotbugs.skip=true
echo.
echo ============ Starting Spring Boot ============
call mvn spring-boot:run -DskipTests
