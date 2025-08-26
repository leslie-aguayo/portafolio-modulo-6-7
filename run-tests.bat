@echo off
set TOKEN=%1
if "%TOKEN%"=="" set TOKEN=demo-token
mvn -DTOKEN=%TOKEN% test
