@echo off
set LIB_DIR=lib
set BIN_DIR=target\classes
set MAIN_CLASS=com.revpay.main.MainApplication

echo Running RevPay...
java -cp "%BIN_DIR%;%LIB_DIR%\*" %MAIN_CLASS%
pause
