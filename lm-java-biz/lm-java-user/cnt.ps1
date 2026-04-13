# 设置UTF-8编码
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

# 参数设置
$branchName = "dev"  # 替换为你的分支名
$sinceDate = "2025-08-01"         # 开始日期
$untilDate = "2025-08-31"         # 结束日期

# 执行统计
$stats = @{}
$currentAuthor = $null

git log --pretty="%aN" --numstat --since=$sinceDate --until=$untilDate $branchName | ForEach-Object {
    if ($_ -match "^([^\d].*)$") {
        # 作者行
        $currentAuthor = $matches[1].Trim()
        if (-not $stats.ContainsKey($currentAuthor)) {
            $stats[$currentAuthor] = @{ Added = 0; Deleted = 0 }
        }
    }
    elseif ($_ -match "^(\d+)\s+(\d+)\s+") {
        # 代码变更行
        $stats[$currentAuthor].Added += [int]$matches[1]
        $stats[$currentAuthor].Deleted += [int]$matches[2]
    }
}

# 输出结果
Write-Host "`n代码行数统计 ($branchName) [$sinceDate 至 $untilDate]`n"
Write-Host "开发者                新增行数    删除行数    净变更"
Write-Host "----------------------------------------------------"

$stats.GetEnumerator() | Sort-Object { $_.Value.Added } -Descending | ForEach-Object {
    $netChange = $_.Value.Added - $_.Value.Deleted
    Write-Host ("{0,-20} {1,10} {2,10} {3,10}" -f $_.Key, $_.Value.Added, $_.Value.Deleted, $netChange)
}