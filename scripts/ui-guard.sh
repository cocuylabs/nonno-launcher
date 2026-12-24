#!/usr/bin/env bash
# UI guard (plan 018, CRITICAL rule 15): outside ui/, screens use the shared pieces and tokens, never their own.
# Rejects, in app/src/main/java outside ui/: a raw dp or sp, a Color(0x…), a Toast, an AlertDialog,
# and Material's Button used directly. Zero (0.dp) is not a size and passes.
set -euo pipefail
cd "$(dirname "$0")/.."
SRC=app/src/main/java/xyz/cocuylabs/nonno

# Each exception names a file and why it may break the rule. Keep the list short.
#   home/HomeScreen.kt: Button. The home tile is the home's own button; it draws only theme roles and tokens.
#   help/PinScreen.kt: Button. The PIN keypad keys; same reason, and they need the key height.
EXCEPT_BUTTON='^(home/HomeScreen\.kt|help/PinScreen\.kt)$'

fail=0
report() {
    echo "ui-guard: $1"
    echo "$2" | sed 's/^/  /'
    fail=1
}

files=$(cd "$SRC" && find . -name '*.kt' -not -path './ui/*' | sed 's#^\./##' | sort)

check() {
    local name=$1 pattern=$2 except=${3:-'^$'}
    local hits=""
    for f in $files; do
        if [[ $f =~ $except ]]; then continue; fi
        local found
        found=$(grep -nE "$pattern" "$SRC/$f" | grep -vE '\b0\.(dp|sp)\b' || true)
        if [[ -n $found ]]; then hits+=$(echo "$found" | sed "s#^#$f:#")$'\n'; fi
    done
    if [[ -n $hits ]]; then report "$name" "$hits"; fi
}

check "raw dp or sp outside ui/ (use Space, Radius, Measure or a ui/ piece)" '\b[0-9]+(\.[0-9]+)?f?\.(dp|sp)\b'
check "raw color outside ui/ (use the theme)" 'Color\(0x'
check "Toast outside ui/ (Nonno never shows a toast)" '\bToast\b'
check "AlertDialog outside ui/ (use NonnoSheet)" '\bAlertDialog\b'
check "Material Button used directly outside ui/ (use WideButton or a ui/ piece)" '^import androidx\.compose\.material3\.Button$' "$EXCEPT_BUTTON"

if [[ $fail -ne 0 ]]; then exit 1; fi
echo "ui-guard: ok"
