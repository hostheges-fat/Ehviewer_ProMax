# Release signing setup

The Release workflow uses a private PKCS#12 keystore supplied through GitHub Actions Secrets. Do not commit the keystore or its password to the repository.

Create these four repository secrets at:
https://github.com/hostheges-fat/Ehviewer_ProMax/settings/secrets/actions

| Secret name | Value |
|---|---|
| `EHVIEWER_RELEASE_KEYSTORE_BASE64` | Base64 text of the private `.p12` / PKCS#12 keystore |
| `EHVIEWER_RELEASE_STORE_PASSWORD` | Keystore password |
| `EHVIEWER_RELEASE_KEY_ALIAS` | Alias of the signing key entry |
| `EHVIEWER_RELEASE_KEY_PASSWORD` | Password of the signing key entry |

For a local PKCS#12 file, encode it as one line, for example:

```sh
base64 < release-signing.p12 | tr -d '\n'
```

Paste that encoded text only into the GitHub Secret value field, never into chat, a commit, workflow logs, or an Actions Variable.

The root-level `test.key` in this repository is publicly readable. Do not use it for production signing. If it contains a private key that has already been exposed publicly, treat that key as compromised and use a new signing identity.

After all four secrets are saved, approve the latest `Release Build Verification` workflow run or trigger a new run. The workflow prepares the keystore in the runner's temporary directory, signs the Release APK, verifies its metadata and APK signature, and uploads only the verified APK.
