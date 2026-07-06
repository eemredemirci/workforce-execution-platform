# Stitch HTML dosyalarini Razor Pages'e donusturur.
$ErrorActionPreference = "Stop"
$webRoot = Split-Path $PSScriptRoot -Parent
$stitchRoot = (Get-ChildItem -Path $webRoot -Directory | Where-Object { $_.Name -like "stitch*" } | Select-Object -First 1).FullName
if (-not $stitchRoot) {
    throw "Stitch tasarim klasoru bulunamadi: $webRoot"
}
$pagesRoot = Join-Path $webRoot "Pages"

$mapping = @(
    @{ Source = "giri_yap"; Target = "Account/Login"; Title = "Giriş Yap"; Route = "/Giris"; ModelNs = "Workforce.Web.Pages.Account"; ModelClass = "LoginModel" }
    @{ Source = "teknik_ofis_ana_kabuk"; Target = "Shell/Index"; Title = "Ana Kabuk"; Route = "/Kabuk"; ModelNs = "Workforce.Web.Pages.Shell"; ModelClass = "IndexModel" }
    @{ Source = "toplu_i_e_aktarma_w_02"; Target = "TanimVerileri/IceAktarma"; Title = "Toplu İçe Aktarma"; Route = "/TanimVerileri/IceAktarma"; ModelNs = "Workforce.Web.Pages.TanimVerileri"; ModelClass = "IceAktarmaModel" }
    @{ Source = "lokasyon_listesi_w_11"; Target = "TanimVerileri/Lokasyonlar"; Title = "Lokasyon Listesi"; Route = "/TanimVerileri/Lokasyonlar"; ModelNs = "Workforce.Web.Pages.TanimVerileri"; ModelClass = "LokasyonlarModel" }
    @{ Source = "i_k_r_l_m_g_zat_w_13"; Target = "TanimVerileri/IsKirilimi"; Title = "İş Kırılımı"; Route = "/TanimVerileri/IsKirilimi"; ModelNs = "Workforce.Web.Pages.TanimVerileri"; ModelClass = "IsKirilimiModel" }
    @{ Source = "ayl_k_plan"; Target = "Planlar/Aylik"; Title = "Aylık Plan"; Route = "/Planlar/Aylik"; ModelNs = "Workforce.Web.Pages.Planlar"; ModelClass = "AylikModel" }
    @{ Source = "g_nl_k_plan_listesi"; Target = "Planlar/Gunluk"; Title = "Günlük Planlar"; Route = "/Planlar/Gunluk"; ModelNs = "Workforce.Web.Pages.Planlar"; ModelClass = "GunlukModel" }
    @{ Source = "g_nl_k_plan_d_zenleme"; Target = "Planlar/Gunluk/Duzenle"; Title = "Günlük Plan Düzenleme"; Route = "/Planlar/Gunluk/Duzenle"; ModelNs = "Workforce.Web.Pages.Planlar.Gunluk"; ModelClass = "DuzenleModel" }
    @{ Source = "onay_listesi_w_06"; Target = "Onaylar/Index"; Title = "Onay Listesi"; Route = "/Onaylar"; ModelNs = "Workforce.Web.Pages.Onaylar"; ModelClass = "IndexModel" }
    @{ Source = "onay_detay_w_07"; Target = "Onaylar/Detay"; Title = "Onay Detayı"; Route = "/Onaylar/Detay"; ModelNs = "Workforce.Web.Pages.Onaylar"; ModelClass = "DetayModel" }
    @{ Source = "fazla_mesai_onaylar_w_08"; Target = "Onaylar/FazlaMesai"; Title = "Fazla Mesai Onayları"; Route = "/Onaylar/FazlaMesai"; ModelNs = "Workforce.Web.Pages.Onaylar"; ModelClass = "FazlaMesaiModel" }
    @{ Source = "g_nl_k_rapor_w_09"; Target = "Raporlar/Gunluk"; Title = "Günlük Operasyon Raporu"; Route = "/Raporlar/Gunluk"; ModelNs = "Workforce.Web.Pages.Raporlar"; ModelClass = "GunlukModel" }
    @{ Source = "kullan_c_listesi_admin_1"; Target = "Admin/Kullanicilar/Index"; Title = "Kullanıcılar"; Route = "/Admin/Kullanicilar"; ModelNs = "Workforce.Web.Pages.Admin.Kullanicilar"; ModelClass = "IndexModel" }
    @{ Source = "kullan_c_olu_turma_admin_2"; Target = "Admin/Kullanicilar/Olustur"; Title = "Yeni Kullanıcı Oluştur"; Route = "/Admin/Kullanicilar/Olustur"; ModelNs = "Workforce.Web.Pages.Admin.Kullanicilar"; ModelClass = "OlusturModel" }
)

function Escape-RazorContent {
    param([string]$Content)
    $escaped = $Content -replace '@', '@@'
    $escaped = $escaped -replace 'https://lh3\.googleusercontent\.com/aida-public/AB6AXuAf6p_3KUT62gsR5AsjUpY0i74JDuLQsFhy3yQNxyOk9hTAMPJuu3Lc6AkMldPbTT_3BSlxG9GckGeOUpsWUl8F5xcKbQeko340yX3qS6qanQZRtWJo9YE62yEne__5H-q6tmP0lJfhfhz1_K8_QVvYB46VH_erLsliVJPessFZWYNbby00nsOHwAEncP-m0gXSJtgWxpAdxL23u3c6Jmg0sRC1NUUz1ZF7cSsZDm5RcV0wNUmPvwxTCA', '~/images/login-illustration.png'
    return $escaped
}

function Get-BodyContent {
    param([string]$Html)
    if ($Html -match '(?s)<body[^>]*>(.*)</body>') {
        return $Matches[1].Trim()
    }
    throw "body bulunamadi: $sourceFile"
}

function Get-PageStyles {
    param([string]$Html)
    $styles = [regex]::Matches($Html, '(?s)<style[^>]*>(.*?)</style>') | ForEach-Object { $_.Groups[1].Value.Trim() }
    return (($styles | Where-Object { $_ -and $_ -notmatch 'material-symbols-outlined' }) -join "`n`n")
}

function Get-BodyClass {
    param([string]$Html)
    if ($Html -match '<body\s+class="([^"]*)"') {
        return $Matches[1]
    }
    return ""
}

foreach ($item in $mapping) {
    $sourceFile = Join-Path (Join-Path $stitchRoot $item.Source) "code.html"
    if (-not (Test-Path $sourceFile)) {
        Write-Warning "Atlaniyor: $sourceFile"
        continue
    }

    $html = Get-Content -Path $sourceFile -Raw -Encoding UTF8
    $bodyContent = Get-BodyContent -Html $html
    $pageStyles = Get-PageStyles -Html $html
    $bodyClass = Get-BodyClass -Html $html

    $targetDir = Join-Path $pagesRoot (Split-Path $item.Target -Parent)
    if ($targetDir -and -not (Test-Path $targetDir)) {
        New-Item -ItemType Directory -Path $targetDir -Force | Out-Null
    }

    $cshtmlPath = Join-Path $pagesRoot "$($item.Target).cshtml"
    $csPath = Join-Path $pagesRoot "$($item.Target).cshtml.cs"

    $styleSection = ""
    if ($pageStyles) {
        $escapedStyles = Escape-RazorContent -Content $pageStyles
        $styleSection = "`n@section StitchStyles {`n<style>`n$escapedStyles`n</style>`n}`n"
    }

    $escapedBody = Escape-RazorContent -Content $bodyContent
    $bodyOpen = if ($bodyClass) { "<div class=`"$bodyClass`">" } else { "<div>" }

    $cshtml = "@page `"$($item.Route)`"`n@model $($item.ModelNs).$($item.ModelClass)`n@{`n    Layout = `"_StitchLayout`";`n    ViewData[`"Title`"] = `"$($item.Title)`";`n}`n$styleSection$bodyOpen`n$escapedBody`n</div>`n"

    $cs = "using Microsoft.AspNetCore.Mvc.RazorPages;`n`nnamespace $($item.ModelNs);`n`npublic class $($item.ModelClass) : PageModel`n{`n    public void OnGet()`n    {`n    }`n}`n"

    Set-Content -Path $cshtmlPath -Value $cshtml -Encoding UTF8NoBOM
    Set-Content -Path $csPath -Value $cs -Encoding UTF8NoBOM
    Write-Host "Olusturuldu: $($item.Target)"
}

Write-Host "Tamamlandi: $($mapping.Count) sayfa"
