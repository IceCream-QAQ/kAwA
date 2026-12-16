#!/usr/bin/env bash
# Diagnostic only. Intentionally overlap two builds in a NEW temporary project.
set -euo pipefail
cd "$(dirname "$0")/.."
work=$(mktemp -d)
echo "Repro directory: $work"
cp NuGet.Config global.json "$work/"
cd "$work"
cat >overlap.csproj <<'XML'
<Project Sdk="DotKt.Sdk">
  <PropertyGroup>
    <OutputType>Exe</OutputType>
    <TargetFramework>net10.0</TargetFramework>
  </PropertyGroup>
  <Target Name="Overlap" BeforeTargets="KotlinCompile" Condition="'$(Delayed)' == 'yes'">
    <Exec Command="timeout 90 sh -c 'until grep -q &quot;lowering BIR&quot; first.log; do sleep 0.05; done'" />
    <Touch Files="Main.kt" />
  </Target>
</Project>
XML
echo 'fun main() = println("ok")' > Main.kt
mkdir -p slow/bin
cat >slow/bin/java <<'SH'
#!/bin/sh
# Widen the race window without touching the compiler or its intermediate files.
sleep 15
exec "$REAL_JAVA" "$@"
SH
chmod +x slow/bin/java
REAL_JAVA=$(command -v java)
export REAL_JAVA
dotnet restore
dotnet build --no-restore >warmup.log 2>&1
touch Main.kt
dotnet build --no-restore >first.log 2>&1 &
first=$!
dotnet build --no-restore -p:Delayed=yes -p:DotKtJavaHome="$work/slow" >second.log 2>&1 &
second=$!
firstStatus=0
secondStatus=0
wait "$first" || firstStatus=$?
wait "$second" || secondStatus=$?
echo "First build exit $firstStatus, second build exit $secondStatus"
grep -F 'bir2cir: Could not find file' first.log
test "$firstStatus" -ne 0 && test "$secondStatus" -eq 0
