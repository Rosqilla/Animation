echo off
REM rotate_and_copy_flames.bat
REM Uso: rotate_and_copy_flames.bat "C:\ruta\a\pngs" [rotacion]
REM rotacion opcional: 0 (por defecto), 90, 180, -90

if "%~1"=="" (
  echo Uso: %~nx0 "C:\ruta\a\pngs" [rotacion_degrees]
  echo Ejemplo: %~nx0 "C:\Users\busca\Desktop\flames" 90
  exit /b 1
)

set SRC=%~1
set ANGLE=%~2
if "%ANGLE%"=="" set ANGLE=0

REM Ruta destino del drawable en el proyecto (ajusta si tu estructura es distinta)
set DST=%~dp0app\src\main\res\drawable

if not exist "%DST%" (
  echo Error: no se encontro la carpeta de destino: %DST%
  exit /b 1
)

REM Crear backup de los frames existentes
set BACKUP=%DST%\backup_flame_old
if not exist "%BACKUP%" mkdir "%BACKUP%"
for %%f in (flame_frame1.png flame_frame2.png flame_frame3.png flame_frame4.png flame_frame5.png flame_frame6.png flame_frame7.png flame_frame8.png) do (
  if exist "%DST%\%%f" move /Y "%DST%\%%f" "%BACKUP%\" >nul
)

echo Copiando y rotando (si procede) archivos desde: %SRC%  ->  %DST%

setlocal enabledelayedexpansion
for /L %%i in (1,1,8) do (
  set NAME=flame_frame%%i.png
  if exist "%SRC%\!NAME!" (
    if "%ANGLE%"=="0" (
      copy /Y "%SRC%\!NAME!" "%DST%\!NAME!" >nul
      echo Copiado: !NAME!
    ) else (
      rem Requiere ImageMagick (comando magick)
      magick convert "%SRC%\!NAME!" -rotate %ANGLE% "%DST%\!NAME!"
      if errorlevel 1 (
        echo Error al rotar !NAME! (comprueba que ImageMagick esta instalado y 'magick' esta en el PATH)
      ) else (
        echo Rotado y copiado: !NAME! -> angulo %ANGLE%
      )
    )
  ) else (
    echo Advertencia: no existe %SRC%\!NAME!
  )
)
endlocal

echo Operacion completada.
pause
