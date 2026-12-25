# Campus Reuse — Live Concurrent HTTP Performance Benchmark
# Measures p50, p95, p99 latency, throughput (req/s), and error rate against Tomcat.
param(
    [string]$BaseUrl = "http://localhost:8080/campus-reuse",
    [int]$TotalRequests = 60,
    [int]$Concurrency = 6
)

$ErrorActionPreference = "Stop"
$endpoints = @("/", "/marketplace", "/search?type=RENT", "/listing?id=1", "/health")

Write-Host "Running performance benchmark: $TotalRequests requests ($Concurrency concurrent workers) against $BaseUrl ..."
$swTotal = [System.Diagnostics.Stopwatch]::StartNew()

$pool = [RunspaceFactory]::CreateRunspacePool(1, $Concurrency)
$pool.Open()
$jobs = @()

for ($i = 0; $i -lt $TotalRequests; $i++) {
    $url = $BaseUrl + $endpoints[$i % $endpoints.Count]
    $ps = [PowerShell]::Create()
    $ps.RunspacePool = $pool
    [void]$ps.AddScript({
        param($targetUrl)
        $sw = [System.Diagnostics.Stopwatch]::StartNew()
        try {
            $resp = Invoke-WebRequest -Uri $targetUrl -UseBasicParsing -TimeoutSec 10
            $sw.Stop()
            return [PSCustomObject]@{ Url = $targetUrl; Status = [int]$resp.StatusCode; Ms = $sw.ElapsedMilliseconds; Ok = ($resp.StatusCode -eq 200) }
        } catch {
            $sw.Stop()
            return [PSCustomObject]@{ Url = $targetUrl; Status = 500; Ms = $sw.ElapsedMilliseconds; Ok = $false }
        }
    }).AddArgument($url)
    $jobs += [PSCustomObject]@{ Pipe = $ps; Handle = $ps.BeginInvoke() }
}

$results = foreach ($j in $jobs) {
    $res = $j.Pipe.EndInvoke($j.Handle)
    $j.Pipe.Dispose()
    $res
}
$pool.Close()
$swTotal.Stop()

$latencies = ($results | Sort-Object Ms | Select-Object -ExpandProperty Ms)
$okCount = ($results | Where-Object { $_.Ok }).Count
$errCount = $TotalRequests - $okCount
$p50 = $latencies[[Math]::Floor($latencies.Count * 0.50)]
$p95 = $latencies[[Math]::Min($latencies.Count - 1, [Math]::Floor($latencies.Count * 0.95))]
$p99 = $latencies[[Math]::Min($latencies.Count - 1, [Math]::Floor($latencies.Count * 0.99))]
$rps = [Math]::Round($TotalRequests / $swTotal.Elapsed.TotalSeconds, 2)

Write-Host "=== PERFORMANCE BENCHMARK RESULTS ==="
Write-Host "Total Requests : $TotalRequests (Success: $okCount, Errors: $errCount)"
Write-Host "Total Duration : $([Math]::Round($swTotal.Elapsed.TotalSeconds, 2)) s"
Write-Host "Throughput     : $rps req/s"
Write-Host "Latency p50    : ${p50} ms"
Write-Host "Latency p95    : ${p95} ms"
Write-Host "Latency p99    : ${p99} ms"

if ($errCount -gt 0) {
    throw "Performance test detected $errCount failed request(s)!"
}
