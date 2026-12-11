#!/usr/bin/env bash
# Migrate the Android source packages and project-facing identifiers:
# ir.hamrahang.* -> ir.scorika.*
# Run from the Scorika repository root:
#   bash android/tools/migrate-to-scorika.sh
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT"
[[ -d android ]] || { echo "Run from scorika repo root (android/ missing)" >&2; exit 1; }

echo "== Moving package directories without overwriting Scorika files =="
while IFS= read -r -d '' source_dir; do
  target_dir="${source_dir%hamrahang}scorika"
  [[ -d "$source_dir" ]] || continue
  mkdir -p "$target_dir"

  while IFS= read -r -d '' source_file; do
    relative="${source_file#"$source_dir"/}"
    target_file="$target_dir/$relative"
    mkdir -p "$(dirname "$target_file")"

    if [[ -e "$target_file" ]]; then
      # Existing Scorika files are kept only when they are the exact renamed
      # equivalent of the old file. Divergent files stop the migration safely.
      temporary="$(mktemp)"
      perl -pe 's/ir\.hamrahang/ir.scorika/g' "$source_file" > "$temporary"
      if cmp -s "$temporary" "$target_file"; then
        rm -f "$source_file" "$temporary"
      else
        rm -f "$temporary"
        echo "CONFLICT: $source_file differs from $target_file; no overwrite performed." >&2
        exit 2
      fi
    else
      mv "$source_file" "$target_file"
    fi
  done < <(find "$source_dir" -type f -print0)

  find "$source_dir" -depth -type d -empty -delete
done < <(find android -type d -name hamrahang -print0 | sort -zr)

echo "== Replacing Android package, theme and brand identifiers =="
find android -type f \( \
  -name '*.kt' -o -name '*.kts' -o -name '*.java' -o -name '*.xml' \
  -o -name '*.toml' -o -name '*.properties' -o -name '*.pro' \
  -o -name '*.md' -o -name '*.html' -o -name '*.sh' \
\) -print0 | while IFS= read -r -d '' file; do
  perl -i -pe '
    s/ir\.hamrahang/ir.scorika/g;
    s/Theme\.HamrahangMobile/Theme.ScorikaMobile/g;
    s/Theme\.Hamrahang/Theme.Scorika/g;
    s/HamrahangMobile/ScorikaMobile/g;
    s/Hamrahang/Scorika/g;
    s/hamrahang(?!\.[A-Za-z]{2,})/scorika/g;
    s/HAMRAHANG/SCORIKA/g;
  ' "$file"
done

# README is project identity documentation; preserve external hostnames.
if [[ -f README.md ]]; then
  perl -i -pe '
    s/Hamrahang/Scorika/g;
    s/hamrahang(?!\.[A-Za-z]{2,})/scorika/g;
    s/HAMRAHANG/SCORIKA/g;
  ' README.md
fi

echo "== Namespace/applicationId verification =="
grep -nE 'applicationId|namespace' android/app-mobile/build.gradle.kts android/core/build.gradle.kts

echo "== Remaining old identifiers (review external URLs/data before changing) =="
grep -RIn --exclude-dir=.git -E 'ir\.hamrahang|Hamrahang|hamrahang|HAMRAHANG' android README.md 2>/dev/null || true

echo "Migration files changed locally. Review with git diff, then build and commit."
