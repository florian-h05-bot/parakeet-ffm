#!/bin/bash
# Checks that x86-64 baseline libraries (built with -DPARAKEET_X86_64_V3=OFF) only use AVX, AVX2,
# FMA, F16C or BMI instructions in functions that are dispatched at run time, i.e. whose names
# mark them as AVX2 / AVX-512 kernels (e.g. parakeet.cpp's ternary kernels, which check
# __builtin_cpu_supports). Any other use would crash CPUs without these features with SIGILL.
#
# Only ELF libraries (Linux) are checked, as they keep the names of internal functions.
# Requires GNU objdump (binutils); override it with the OBJDUMP environment variable. TZCNT is not
# reported, as CPUs without BMI1 execute it as BSF.
#
# Usage: check_baseline_isa.sh <libparakeet.so>...
set -euo pipefail

OBJDUMP=${OBJDUMP:-objdump}

if [ $# -eq 0 ]; then
  echo "Usage: $0 <libparakeet.so>..." >&2
  exit 2
fi

# Names of functions that may use these instructions because they are only called after a
# run-time CPU check.
DISPATCHED='avx2|avx512|_512[<(]'

failed=0
for lib in "$@"; do
  disassembly=$("$OBJDUMP" -d --no-show-raw-insn -C "$lib")
  # Count VEX-encoded (v*) and BMI1/BMI2 instructions per function
  offenders=$(echo "$disassembly" | awk '
    /^[0-9a-f]+ <.*>:$/ { fn = $0; sub(/^[0-9a-f]+ </, "", fn); sub(/>:$/, "", fn); next }
    /^ *[0-9a-f]+:[ \t]+(v[a-z0-9]+|(shlx|shrx|sarx|rorx|bzhi|pdep|pext|andn|mulx|blsi|blsr|blsmsk)[lq]?)[ \t]/ { count[fn]++ }
    END { for (fn in count) print count[fn] "\t" fn }' | grep -Ev "$DISPATCHED" | sort -rn || true)
  if [ -n "$offenders" ]; then
    echo "error: $lib uses AVX/BMI instructions outside of run-time dispatched functions:" >&2
    echo "$offenders" | head -50 >&2
    failed=1
  else
    echo "$lib: OK"
  fi
done
exit $failed
