param([Parameter(Mandatory=$true)][string]$ProtegeDir)
$ErrorActionPreference='Stop'
$Root=Split-Path $PSScriptRoot -Parent
$Dest=Join-Path $env:TEMP 'CF321-SmartAdvisor-Tools'
New-Item -ItemType Directory -Force -Path $Dest | Out-Null
$Java=Join-Path $ProtegeDir 'jre\bin\java.exe'
$HermiT=(Get-ChildItem -Path "$ProtegeDir\plugins\org.semanticweb.hermit-*.jar" -File | Select-Object -First 1).FullName
if(!(Test-Path $Java) -or !$HermiT){throw 'Select the Protégé installation directory, not the executable.'}
$deps=@(
    @('https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.33.0/ecj-3.33.0.jar','ecj.jar'),
    @('https://repo.maven.apache.org/maven2/net/sf/trove4j/trove4j/3.0.3/trove4j-3.0.3.jar','trove4j.jar')
)
foreach($dep in $deps){
    $out=Join-Path $Dest $dep[1]
    if(!(Test-Path $out)){
        Invoke-WebRequest -Uri $dep[0] -OutFile $out -TimeoutSec 25
        $expected=(Invoke-RestMethod -Uri ($dep[0]+'.sha1') -TimeoutSec 25).Trim()
        if((Get-FileHash -LiteralPath $out -Algorithm SHA1).Hash -ne $expected){throw "Checksum mismatch: $out"}
    }
}
$OwlApi=Join-Path $ProtegeDir 'bundles\owlapi-osgidistribution.jar'
python -c "import sys,pathlib,zipfile; dest=pathlib.Path(sys.argv[1]); [(dest/pathlib.PurePosixPath(n).name).write_bytes(z.read(n)) for f in sys.argv[2:] for z in [zipfile.ZipFile(f)] for n in z.namelist() if n.endswith('.jar')]" $Dest $OwlApi $HermiT
if($LASTEXITCODE -ne 0){throw 'Dependency extraction failed. Python 3 is needed for this harness.'}
$cp=(@((Get-ChildItem "$ProtegeDir\bundles\*.jar").FullName)+@($HermiT)+@((Get-ChildItem "$Dest\*.jar").FullName | Where-Object {$_ -notlike '*\ecj.jar'})) -join ';'
& $Java -jar "$Dest\ecj.jar" -source 11 -target 11 -proc:none -encoding UTF-8 -classpath $cp -d $Dest "$Root\tools\AdvisorCheck.java"
if($LASTEXITCODE -ne 0){throw 'Test compilation failed.'}
& $Java '-Dlogback.configurationFile=NUL' -cp "$Dest;$cp" AdvisorCheck "$Root\ontology\SmartAcademicAdvisor.owl" "$Root\ontology\SmartAcademicAdvisor_After.owl" > "$Dest\out.log"
if($LASTEXITCODE -ne 0){Get-Content "$Dest\out.log" -Tail 18; throw 'Reasoner test failed.'}
$rows=Get-Content "$Dest\out.log" | Where-Object {$_ -match '^("baseline"|"after"|scenario,)'}
if($rows.Count -ne 17){throw "Expected 17 CSV lines but found $($rows.Count)"}
$rows | Set-Content -LiteralPath "$Root\tests\RESULTS.csv" -Encoding UTF8
$rows
