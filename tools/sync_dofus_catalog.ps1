param(
    [string]$ProjectRoot = (Split-Path -Parent $PSScriptRoot)
)

$ErrorActionPreference = "Stop"

$apiBaseUrl = "https://api.dofusdu.de/dofus3/v1/fr/items"
$categories = [ordered]@{
    equipment = 3000
    consumables = 2500
    resources = 3000
    cosmetics = 2000
    quest = 3000
}
$assetPath = Join-Path $ProjectRoot "app/src/main/assets/dofus_all_items_fr.json"
$temporaryDirectory = Join-Path ([System.IO.Path]::GetTempPath()) ("tradeprofit-dofus-" + [Guid]::NewGuid())

New-Item -ItemType Directory -Path $temporaryDirectory | Out-Null

try {
    $items = foreach ($category in $categories.Keys) {
        $apiUrl = "$apiBaseUrl/$category/all"
        $apiResponsePath = Join-Path $temporaryDirectory "$category.json"
        & curl.exe --fail --silent --show-error --location --output $apiResponsePath $apiUrl
        if ($LASTEXITCODE -ne 0) {
            throw "Could not download the Dofusdude $category catalog."
        }

        $apiJson = [System.IO.File]::ReadAllText($apiResponsePath, [System.Text.Encoding]::UTF8)
        $apiResponse = $apiJson | ConvertFrom-Json
        $categoryItems = @($apiResponse.items)
        if ($categoryItems.Count -lt $categories[$category]) {
            throw "The API returned only $($categoryItems.Count) $category items; refusing to replace the catalog."
        }
        $categoryItems
    }
    $items = @($items | Sort-Object ankama_id -Unique | Sort-Object name)

    $catalogItems = foreach ($item in $items) {
        $iconUrl = [string]$item.image_urls.icon
        if ($iconUrl -notmatch '^https://api\.dofusdu\.de/dofus3/v1/img/item/[0-9]+-64\.png$') {
            throw "Unexpected icon URL for Ankama item $($item.ankama_id)."
        }
        [ordered]@{
            name = [string]$item.name
            level = [int]$item.level
            type = [string]$item.type.name
            ankamaId = [int]$item.ankama_id
            iconUrl = $iconUrl
        }
    }
    $catalog = [ordered]@{
        source = "Dofusdude API (Dofus 3, French)"
        sourceUrl = "https://docs.dofusdu.de/dofus3/v1/"
        categories = @($categories.Keys)
        items = $catalogItems
    }
    $catalogJson = $catalog | ConvertTo-Json -Depth 5 -Compress
    [System.IO.File]::WriteAllText(
        $assetPath,
        $catalogJson,
        [System.Text.UTF8Encoding]::new($false)
    )

    "Synced metadata for $($items.Count) items across $($categories.Count) categories. Icons remain remote and are cached lazily by the app."
}
finally {
    if (Test-Path -LiteralPath $temporaryDirectory) {
        Remove-Item -LiteralPath $temporaryDirectory -Recurse -Force
    }
}
