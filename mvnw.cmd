@echo off
setlocal enabledelayedexpansion

set MAVEN_PROJECTBASEDIR=%CD%
set MAVEN_HOME=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper

if not exist "%MAVEN_HOME%" (
  echo Downloading Maven Wrapper...
  mkdir "%MAVEN_HOME%" 2>nul
  curl -o "%MAVEN_HOME%\maven-wrapper.jar" https://github.com/microsoft/vscode-java-pack/raw/main/resources/maven-wrapper/maven-wrapper.jar
  curl -o "%MAVEN_HOME%\maven-wrapper.properties" https://raw.githubusercontent.com/microsoft/vscode-java-pack/main/resources/maven-wrapper/maven-wrapper.properties
)

java -jar "%MAVEN_HOME%\maven-wrapper.jar" %*