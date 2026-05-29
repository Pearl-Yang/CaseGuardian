@echo off
cd /d D:\ProjectSpace\LawyerAssistant\government_edition\backend
echo Compiling with strict mode disabled...
mvn clean compile -DskipTests -Dmaven.javadoc.skip=true -Dcheckstyle.skip=true -Dspotbugs.skip=true -Dlicense.skip=true -Dmaven.main.skip=false 2>compile_errors.txt
echo.
echo Build status: %ERRORLEVEL%
echo Checking errors...
type compile_errors.txt | findstr "ERROR"
pause
echo.
echo Attempting to run...
mvn spring-boot:run -DskipTests -Dcheckstyle.skip=true -Dspotbugs.skip=true
