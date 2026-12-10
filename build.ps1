param(
    [string]$TomcatWebapps
)

$ErrorActionPreference = "Stop"
Push-Location $PSScriptRoot
try {
    Remove-Item "webapp\WEB-INF\classes\servlet\Report*.class" -Force -ErrorAction SilentlyContinue
    Remove-Item "webapp\WEB-INF\classes\servlet\DataPaths.class" -Force -ErrorAction SilentlyContinue
    Remove-Item 'webapp\WEB-INF\classes\servlet\AccountStore$Account.class' -Force -ErrorAction SilentlyContinue
    $sourceFiles = Get-ChildItem model, servlet -Filter *.java -File | ForEach-Object { $_.FullName }
    & javac -cp "lib\servlet-api.jar" -d "webapp\WEB-INF\classes" $sourceFiles
    if ($LASTEXITCODE -ne 0) { throw "Java compilation failed." }

    New-Item -ItemType Directory -Force -Path "webapp\WEB-INF\lib" | Out-Null
    Copy-Item "lib\h2-2.4.240.jar" "webapp\WEB-INF\lib\h2-2.4.240.jar" -Force
    & jar cf "unifind.war" -C "webapp" .
    if ($LASTEXITCODE -ne 0) { throw "WAR packaging failed." }

    if ($TomcatWebapps) {
        if (-not (Test-Path $TomcatWebapps -PathType Container)) {
            throw "Tomcat webapps folder not found: $TomcatWebapps"
        }
        Copy-Item "unifind.war" (Join-Path $TomcatWebapps "unifind.war") -Force
        Write-Host "Built and copied unifind.war to $TomcatWebapps"
    } else {
        Write-Host "Built unifind.war. Pass -TomcatWebapps to deploy it."
    }
} finally {
    Pop-Location
}
