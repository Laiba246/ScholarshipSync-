@echo off
mvn exec:java
if errorlevel 1 pause
