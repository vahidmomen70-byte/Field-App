# FIELDIX offline license issuing

The Android app verifies offline activation codes using RSA/SHA-256. The private key is not part of this repository; keep it in a secure offline location and never place it in the Android project or distribute it with the app.

## Requirements

Python 3.9+ and the `cryptography` package:

```bash
python -m pip install cryptography
```

## Issue a perpetual license

1. Install FIELDIX on the target device.
2. Open **مدیریت لایسنس** and copy the displayed device ID.
3. On the license issuer computer, run:

```bash
python tools/issue_license.py --private-key /secure/path/FIELDIX_PRIVATE_SIGNING_KEY.pem --device-id "DEVICE_ID" --edition "Professional" --perpetual
```

## Issue a time-limited license

```bash
python tools/issue_license.py --private-key /secure/path/FIELDIX_PRIVATE_SIGNING_KEY.pem --device-id "DEVICE_ID" --edition "Trial" --expires-days 30
```

Copy the one-line token printed by the tool into the activation field in FIELDIX. The app checks the RSA signature, product name, device binding, and expiration locally; internet access is not required for activation.

The device ID is derived from Android's app-scoped ANDROID_ID. Factory reset, Android profile changes, or signing/application identity changes may require a replacement license. Time-limited licenses currently rely on the device clock; this offline design does not provide remote revocation or trusted-clock enforcement.

## Key handling

- Never commit the private PEM key to GitHub.
- Keep at least one encrypted offline backup.
- If the private key is exposed, this signing key must be replaced and the app's embedded public key updated in a new release.
