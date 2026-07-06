#!/bin/bash
export PATH="/f/nvm/nodejs:$PATH"
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR/traveler-app-frontend"
exec node node_modules/vite/bin/vite.js --host
