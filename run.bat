@echo off
echo Running project with Maven Wrapper...

call mvnw.cmd clean package

if exist target\*.jar (
    for %%f in (target\*.jar) do (
        java -jar "%%f"
        goto end
    )
) else (
    echo ERROR: JAR file not found in target folder!
)

:end
pause
