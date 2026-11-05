$ErrorActionPreference = 'Stop'
$reportRoot = [System.IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$wordApp = New-Object -ComObject Word.Application
$wordApp.Visible = $false
$wordApp.DisplayAlerts = 0
try {
    foreach ($reportFile in (Get-ChildItem -LiteralPath $reportRoot -Filter '*.docx')) {
        $reportDoc = $null
        try {
            $reportDoc = $wordApp.Documents.Open($reportFile.FullName, $false, $false)
            $null = $reportDoc.Fields.Update()
            $reportDoc.Repaginate()
            foreach ($toc in $reportDoc.TablesOfContents) { $toc.Update() }
            $reportDoc.Repaginate()
            $reportDoc.Save()
            $qaPath = Join-Path $reportRoot ('.qa/' + $reportFile.BaseName)
            $null = New-Item -ItemType Directory -Force -Path $qaPath
            $pdfPath = Join-Path $qaPath ($reportFile.BaseName + '.pdf')
            $reportDoc.ExportAsFixedFormat($pdfPath, 17)
            Write-Output ($reportFile.Name + ': ' + $reportDoc.ComputeStatistics(2) + ' pages')
        }
        finally { if ($null -ne $reportDoc) { $reportDoc.Close(0) } }
    }
}
finally {
    $wordApp.Quit()
    [System.Runtime.InteropServices.Marshal]::ReleaseComObject($wordApp) | Out-Null
}
