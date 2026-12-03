# IntelliJ 창을 원래 해상도 그대로 찍는다 (교안 ij_* 화면용, 강사용).
#   powershell -File tools\grab_window.ps1 docs\images\ij_j_run_nplus1.png
# 창 위치는 Windows 에 물어서 얻는다 (화면 배율 보정을 위해 DPI 인식을 켠다).
param([string]$Out, [string]$Process = "idea64")
Add-Type -AssemblyName System.Drawing
Add-Type @"
using System; using System.Runtime.InteropServices;
public class W {
  [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr h, out RECT r);
  [DllImport("user32.dll")] public static extern bool SetProcessDPIAware();
  [DllImport("user32.dll")] public static extern bool PrintWindow(IntPtr h, IntPtr hdc, uint flags);
  public struct RECT { public int L, T, R, B; }
}
"@
[W]::SetProcessDPIAware() | Out-Null
$p = Get-Process $Process | Where-Object { $_.MainWindowHandle -ne 0 } | Select-Object -First 1
$r = New-Object W+RECT
[W]::GetWindowRect($p.MainWindowHandle, [ref]$r) | Out-Null
# PrintWindow: 다른 창에 가려져 있어도 그 창의 내용만 그려 받는다 (2 = PW_RENDERFULLCONTENT)
$w = $r.R - $r.L; $h = $r.B - $r.T
$bmp = New-Object Drawing.Bitmap $w, $h
$g = [Drawing.Graphics]::FromImage($bmp)
$hdc = $g.GetHdc()
[W]::PrintWindow($p.MainWindowHandle, $hdc, 2) | Out-Null
$g.ReleaseHdc($hdc)
# 창 그림자(투명 테두리) 몇 픽셀은 잘라 낸다
$crop = $bmp.Clone((New-Object Drawing.Rectangle 8, 0, ($w - 16), ($h - 8)), $bmp.PixelFormat)
$crop.Save($Out, [Drawing.Imaging.ImageFormat]::Png)
"saved $Out $($crop.Width)x$($crop.Height)"
