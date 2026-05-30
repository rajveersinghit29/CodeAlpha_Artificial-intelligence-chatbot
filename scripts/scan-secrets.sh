#!/usr/bin/env bash
# Quick repository secret scanner (simple grep-based)
set -euo pipefail
root_dir="$(cd "$(dirname "$0")/.." && pwd)"
echo "Scanning repository for likely secrets..."
patterns=("api[_-]?key" "apikey" "secret" "password" "token" "aws_" "private key" "BEGIN RSA PRIVATE KEY" "ACCESS_KEY" "SECRET_KEY" "GITHUB_TOKEN" "OPENAI_API_KEY")
for p in "${patterns[@]}"; do
  echo "--- pattern: $p ---"
  grep -RIn --exclude-dir=.git --exclude=*.class --exclude-dir=target -E "$p" "$root_dir" || true
done
echo "Scan complete. Review any matches above and remove or rotate secrets as needed."
