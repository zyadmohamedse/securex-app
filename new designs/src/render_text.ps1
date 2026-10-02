param(
    [Parameter(Mandatory=$true)][string]$ManifestPath,
    [Parameter(Mandatory=$true)][string]$FontDirectory
)

$ErrorActionPreference = 'Stop'

Add-Type -AssemblyName System.Drawing
$fontCollection = [System.Drawing.Text.PrivateFontCollection]::new()
$fontCollection.AddFontFile((Join-Path $FontDirectory 'IBMPlexSansArabic-Regular.ttf'))
$fontCollection.AddFontFile((Join-Path $FontDirectory 'IBMPlexSansArabic-SemiBold.ttf'))
$family = $fontCollection.Families | Where-Object { $_.Name -like '*Plex Sans Arabic*' } | Select-Object -First 1
if (-not $family) { throw 'IBM Plex Sans Arabic was not loaded.' }

$boards = Get-Content -LiteralPath $ManifestPath -Raw -Encoding utf8 | ConvertFrom-Json
foreach ($board in $boards) {
    $imagePath = [string]$board.path
    $bitmap = [System.Drawing.Bitmap]::new($imagePath)
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $graphics.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit

    foreach ($item in $board.text) {
        $style = if ($item.bold) { [System.Drawing.FontStyle]::Bold } else { [System.Drawing.FontStyle]::Regular }
        $font = [System.Drawing.Font]::new($family, [single]($item.size * 3), $style, [System.Drawing.GraphicsUnit]::Pixel)
        $color = [System.Drawing.ColorTranslator]::FromHtml([string]$item.color)
        $brush = [System.Drawing.SolidBrush]::new($color)
        $format = [System.Drawing.StringFormat]::new()
        $format.FormatFlags = [System.Drawing.StringFormatFlags]::DirectionRightToLeft -bor [System.Drawing.StringFormatFlags]::NoWrap
        $format.LineAlignment = [System.Drawing.StringAlignment]::Near
        $y = [single](($item.y - 2) * 3)
        if ($item.anchor -eq 'lt') {
            $format.Alignment = [System.Drawing.StringAlignment]::Far
            $rect = [System.Drawing.RectangleF]::new([single]($item.x * 3),$y,[single]((390-$item.x)*3),[single]($item.size*6))
        } else {
            $format.Alignment = [System.Drawing.StringAlignment]::Near
            $rect = [System.Drawing.RectangleF]::new(0,$y,[single]($item.x*3),[single]($item.size*6))
        }
        $graphics.DrawString([string]$item.value,$font,$brush,$rect,$format)
        $format.Dispose(); $brush.Dispose(); $font.Dispose()
    }

    $graphics.Dispose()
    $tempPath = "$imagePath.tmp.png"
    $bitmap.Save($tempPath,[System.Drawing.Imaging.ImageFormat]::Png)
    $bitmap.Dispose()
    Move-Item -LiteralPath $tempPath -Destination $imagePath -Force
}
$fontCollection.Dispose()
