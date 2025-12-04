#!/bin/bash

echo "=== SSH Signing Key Generator ==="

read -p "Enter your name: " NAME
read -p "Enter your email: " EMAIL

KEY_PATH="$HOME/.ssh/${NAME}_signing_key"

echo "Generating SSH signing key at: $KEY_PATH"

ssh-keygen -t ed25519 -C "$EMAIL" -f "$KEY_PATH"

echo ""
echo "=== Public Key (Add to GitHub as SSH Signing Key) ==="
cat "${KEY_PATH}.pub"
echo ""
echo "Copy the above key and paste it into GitHub:"
echo "GitHub → Settings → SSH and GPG Keys → New SSH Key → Signing Key"
