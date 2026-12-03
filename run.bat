@echo off
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt || (del sources.txt & pause & exit /b 1)
del sources.txt
java -cp out app.AuctionMain
