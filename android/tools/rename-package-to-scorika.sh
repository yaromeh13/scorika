#!/usr/bin/env bash
# Full rename: ir.hamrahang.* -> ir.scorika.*
# Run from repository root:
#   bash android/tools/rename-package-to-scorika.sh
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT"

if [[ ! -d android ]]; then
  echo "Run from scorika repo root (android/ missing)" >&2
  exit 1
fi

echo "== Moving source directories =="
find android -type d -name hamrahang | sort -r | while read -r d; do
  dest="${d%hamrahang}scorika"
  if [[ -d "$dest" ]]; then
    shopt -s dotglob nullglob
    for item in "$d"/*; do
      base="$(basename "$item")"
      if [[ -e "$dest/$base" ]]; then
        rm -rf "$dest/$base"
      fi
      mv "$item" "$dest/"
    done
    rmdir "$d" 2>/dev/null || rm -rf "$d"
  else
    mv "$d" "$dest"
  fi
  echo "moved $d -> $dest"
done

echo "== Replacing identifiers in text files =="
find android -type f \( \
  -name '*.kt' -o -name '*.kts' -o -name '*.xml' -o -name '*.toml' \
  -o -name '*.properties' -o -name '*.md' -o -name '*.html' -o -name '*.pro' \
  -o -name '*.java' \) -print0 | while IFS= read -r -d '' f; do
  perl -i -pe '
    s/ir\.hamrahang\.app/ir.scorika.app/g;
    s/ir\.hamrahang\.core/ir.scorika.core/g;
    s/ir\.hamrahang\.tv/ir.scorika.tv/g;
    s/ir\.hamrahang/ir.scorika/g;
    s/Theme\.HamrahangMobile/Theme.ScorikaMobile/g;
    s/Theme\.Hamrahang/Theme.Scorika/g;
    s/HamrahangMobile/ScorikaMobile/g;
    s/Hamrahang/Scorika/g;
    s/hamrahang/scorika/g;
    s/HAMRAHANG/SCORIKA/g;
  ' "$f"
done

if [[ -f android/preview/hamrahang.html ]]; then
  mv android/preview/hamrahang.html android/preview/scorika.html 2>/dev/null || true
fi

echo "== Verify applicationId / namespace =="
grep -n "applicationId\|namespace" android/app-mobile/build.gradle.kts android/core/build.gradle.kts || true

echo "== Remaining hamrahang refs (should be empty) =="
if grep -RIn --exclude-dir=.git -E 'hamrahang|Hamrahang|HAMRAHANG' android 2>/dev/null; then
  echo "WARNING: still some refs above" >&2
else
  echo "OK: no hamrahang left under android/"
fi

echo "Done. Next:"
echo "  git add -A android"
echo "  git commit -m \"Rename package to ir.scorika.* / applicationId ir.scorika.app\""
echo "  git push"
