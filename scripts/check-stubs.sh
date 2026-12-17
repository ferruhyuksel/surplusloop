#!/usr/bin/env bash
# Sprint 2 sonu (entegrasyon günü) kontrolü: backend/src/main'de hiç ...Stub sınıfı kalmamalı (PLAN Bölüm 1, Ek C).
# Kullanım: scripts/check-stubs.sh   → kalan stub'ları sahipleriyle listeler; yoksa 0, varsa 1 ile çıkar.
set -euo pipefail
cd "$(dirname "$0")/../backend/src/main/java/com/surplusloop"

owner() {
  case "$1" in
    auth|user|audit|file) echo Ferruh ;;
    listing) echo Seyyidziya ;;
    search|notification) echo Polat ;;
    stock|reservation) echo Emircan ;;
    agreement|commission) echo Furkan ;;
    dashboard) echo Yusuf ;;
    *) echo "?" ;;
  esac
}

stubs=$(find . -name '*Stub.java' | sort)
if [ -z "$stubs" ]; then
  echo "✔ Stub kalmadı."
  exit 0
fi
echo "✘ Silinmemiş stub'lar:"
for f in $stubs; do
  module=$(echo "$f" | cut -d/ -f2)
  printf '  %-12s %s\n' "$(owner "$module")" "${f#./}"
done
exit 1
