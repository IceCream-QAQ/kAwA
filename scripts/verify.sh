#!/usr/bin/env bash
# Serialize builds of the same outputs. Neither desktop nor Xvfb is required.
set -euo pipefail
cd "$(dirname "$0")/.."
dotnet restore --locked-mode
dotnet build --no-restore
dotnet run --project tests --no-build
mkdir -p artifacts

render_sample() {
    local demo="$1" output="$2"
    shift 2
    dotnet run --project samples --no-build -- "$demo" "$output" "$@"
    test -s "$output"
}

for demo in counter todo studio catalog; do
    render_sample "$demo" "artifacts/$demo.png"
done
for page in text window icons; do
    render_sample catalog "artifacts/catalog-$page.png" "--route=/$page"
done
