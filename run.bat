@echo off
setlocal
cd /d "%~dp0"

if not exist out mkdir out
javac --release 21 -d out src\main\java\com\example\employeemanagement\*.java
if errorlevel 1 exit /b 1

java -cp out com.example.employeemanagement.EmployeeManagementApp