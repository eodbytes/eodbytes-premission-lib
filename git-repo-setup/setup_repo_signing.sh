#!/bin/bash

echo "=== Git Repo Signing Config ==="

read -p "Enter your signing key name (same as used in key generation script): " KEYNAME

KEY_PATH="$HOME/.ssh/${KEYNAME}_signing_key.pub"

if [ ! -f "$KEY_PATH" ]; then
    echo "Error: Public key not found at $KEY_PATH"
    exit 1
fi

echo "Configuring Git signing for this repository..."

git config gpg.format ssh
git config user.signingkey "$KEY_PATH"
git config commit.gpgsign true

echo "Done! Signing enabled for this repo only."
echo "Key used: $KEY_PATH"
