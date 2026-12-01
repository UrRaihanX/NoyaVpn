#!/usr/bin/env sh
set -eu

ROOT="$(git rev-parse --show-toplevel)"
cd "$ROOT"

if [ ! -f .gitmodules ]; then
  echo "Missing .gitmodules. Run this from a NoyaVPN checkout." >&2
  exit 1
fi

git submodule sync --recursive
git submodule update --init --recursive third_party/openvpn3

EXPECTED="cff0fa4205c2d88dcb59c695f41c89fea2f254c7"
ACTUAL="$(git -C third_party/openvpn3 rev-parse HEAD)"
if [ "$ACTUAL" != "$EXPECTED" ]; then
  echo "OpenVPN 3 Core revision mismatch: expected $EXPECTED, got $ACTUAL" >&2
  exit 1
fi

echo "OpenVPN 3 Core source checked out at $ACTUAL"
