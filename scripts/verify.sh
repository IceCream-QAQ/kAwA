#!/usr/bin/env bash
# Serialize builds of the same outputs. Neither desktop nor Xvfb is required.
set -euo pipefail
cd "$(dirname "$0")/.."
dotnet restore --locked-mode
dotnet build --no-restore
dotnet run --project tests --no-build
mkdir -p artifacts
for demo in counter todo studio catalog; do
    dotnet run --project samples --no-build -- "$demo" "artifacts/$demo.png"
    test -s "artifacts/$demo.png"
done
