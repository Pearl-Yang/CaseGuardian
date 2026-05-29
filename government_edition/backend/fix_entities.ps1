# PowerShell script to fix Lombok annotations in entity classes
$entityDir = "D:\ProjectSpace\LawyerAssistant\government_edition\backend\src\main\java\com\legal\government\entity"

Get-ChildItem -Path $entityDir -Filter "*.java" | ForEach-Object {
    $file = $_
    $content = Get-Content $file.FullName -Raw
    
    # Check if @Data annotation already exists
    if ($content -notmatch '@Data') {
        # Add import for lombok.Data if not present
        if ($content -notmatch 'import lombok.Data') {
            $content = $content -replace '(package .*;)', "$1`nimport lombok.Data;"
        }
        
        # Add @Data annotation after @TableName
        $content = $content -replace '(@TableName\([^)]+\))', '$1' + "`n@Data"
        
        Set-Content -Path $file.FullName -Value $content
        Write-Host "Fixed: $($file.Name)"
    } else {
        Write-Host "Already has @Data: $($file.Name)"
    }
}

Write-Host "Done!"
