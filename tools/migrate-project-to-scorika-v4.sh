#!/usr/bin/env bash
# Full project migration: old Hamrahang package/brand identifiers -> Scorika.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
[[ -d android ]] || { echo "Run from repository root." >&2; exit 1; }

echo "== Relocating Android package directories =="
while IFS= read -r -d '' source_dir; do
  target_dir="${source_dir%hamrahang}scorika"
  [[ -d "$source_dir" ]] || continue
  mkdir -p "$target_dir"
  while IFS= read -r -d '' source_file; do
    relative="${source_file#"$source_dir"/}"
    target_file="$target_dir/$relative"
    mkdir -p "$(dirname "$target_file")"
    if [[ -e "$target_file" ]]; then
      normalized="$(mktemp)"
      perl -pe 's/ir[.]hamrahang/ir.scorika/g' "$source_file" > "$normalized"
      if [[ "$relative" == "app/ui/AppDialogStyle.kt" && "$target_file" == *"/ir/scorika/app/ui/AppDialogStyle.kt" ]]; then
        # The Scorika copy already uses the new ScorikaDialog styles.
        rm -f "$source_file" "$normalized"
      elif cmp -s "$normalized" "$target_file"; then
        rm -f "$source_file" "$normalized"
      else
        rm -f "$normalized"
        echo "STOP: conflicting files: $source_file <> $target_file" >&2
        exit 2
      fi
    else
      mv "$source_file" "$target_file"
    fi
  done < <(find "$source_dir" -type f -print0)
  find "$source_dir" -depth -type d -empty -delete
done < <(find android -type d -name hamrahang -print0 | sort -zr)

if [[ -f android/preview/hamrahang.html ]]; then
  [[ ! -e android/preview/scorika.html ]] || { echo "Preview name conflict." >&2; exit 3; }
  mv android/preview/hamrahang.html android/preview/scorika.html
fi

echo "== Updating all project-owned text files =="
find . -type f \(
  -name '*.kt' -o -name '*.kts' -o -name '*.java' -o -name '*.xml' \
  -o -name '*.toml' -o -name '*.properties' -o -name '*.pro' \
  -o -name '*.md' -o -name '*.html' -o -name '*.php' -o -name '*.js' \
  -o -name '*.css' -o -name '*.json' -o -name '*.yml' -o -name '*.yaml' \
  -o -name '*.sh' -o -name '*.svg' -o -name '*.txt' \
\) -not -path './.git/*' \
   -not -path './tools/migrate-project-to-scorika.sh' \
   -not -path './tools/migrate-project-to-scorika-v2.sh' \
   -not -path './tools/migrate-project-to-scorika-v3.sh' \
   -not -path './tools/migrate-project-to-scorika-v4.sh' -print0 |
while IFS= read -r -d '' file; do
  perl -i -pe '
    s/ir[.]hamrahang/ir.scorika/g;
    s/Theme[.]HamrahangMobile/Theme.ScorikaMobile/g;
    s/Theme[.]Hamrahang/Theme.Scorika/g;
    s/HamrahangMobile/ScorikaMobile/g;
    s/Hamrahang/Scorika/g;
    s/hamrahang(?![.][A-Za-z]{2,})/scorika/g;
    s/HAMRAHANG/SCORIKA/g;
  ' "$file"
done

echo "== Removing obsolete migration helpers =="
rm -f android/tools/rename-package-to-scorika.sh android/tools/migrate-to-scorika.sh
rm -f tools/migrate-project-to-scorika.sh tools/migrate-project-to-scorika-v2.sh tools/migrate-project-to-scorika-v3.sh

echo "== Verifying application namespaces =="
grep -nE 'applicationId|namespace' android/app-mobile/build.gradle.kts android/core/build.gradle.kts
if grep -RIn --exclude-dir=.git --exclude='migrate-project-to-scorika-v4.sh' -E 'ir[.]hamrahang|Hamrahang|hamrahang([/[:space:]?]|$)|HAMRAHANG' .; then
  echo "STOP: old identifiers remain; inspect the lines above." >&2
  exit 4
fi
echo "Migration completed: no old package/brand identifiers remain in project text files."
