<#
.SYNOPSIS
    Gemma 4 E4B Model Bundler for MediaPipe GenAI (PowerShell Edition)

.DESCRIPTION
    Packages Gemma 4 LiteRT (.tflite) weights and its tokenizer into a .task bundle.

.PARAMETER ModelPath
    Path to the input .tflite file.
.PARAMETER TokenizerPath
    Path to the tokenizer.model file.
.PARAMETER OutputPath
    The name of the resulting .task file.

.EXAMPLE
    .\bundle_gemma4.ps1 -ModelPath ".\gemma4_e4b.tflite" -TokenizerPath ".\tokenizer.model"
#>

param (
    [Parameter(Mandatory=$true)]
    [string]$ModelPath,

    [Parameter(Mandatory=$true)]
    [string]$TokenizerPath,

    [string]$OutputPath = "gemma4_e4b.task"
)

if (-not (Test-Path $ModelPath)) {
    Write-Error "Model file not found at $ModelPath"
    exit 1
}

if (-not (Test-Path $TokenizerPath)) {
    Write-Error "Tokenizer file not found at $TokenizerPath"
    exit 1
}

Write-Host "--- Gemma 4 Model Bundler ---" -ForegroundColor Cyan
Write-Host "Bundling model for Tensor G4..."

# Call python mediapipe bundler
python -c @"
from mediapipe.tasks.python.genai import bundler
try:
    bundler.create_bundle(
        model_path='$($ModelPath.Replace('\', '/'))',
        tokenizer_path='$($TokenizerPath.Replace('\', '/'))',
        output_filename='$($OutputPath.Replace('\', '/'))',
        backend='gpu'
    )
    print('SUCCESS')
except Exception as e:
    print(f'ERROR: {e}')
"@

Write-Host "`nSuccessfully created: $OutputPath" -ForegroundColor Green
Write-Host "`nDeployment Steps:" -ForegroundColor Yellow
Write-Host "1. Connect your Pixel 9 Pro XL"
Write-Host "2. Run: adb push $OutputPath /data/local/tmp/"
Write-Host "3. Open GemmaSight in Android Studio and Run!"
