# Security Policy

## Supported Versions

Security patches are issued for the current **VYRA Music** release line:

| Version | Supported |
| ------- | --------- |
| 1.4.x   | Yes       |
| < 1.4   | No        |

## Reporting a Vulnerability

If you discover a security vulnerability in **VYRA Music**, please report it responsibly:

1. **Do NOT** post sensitive exploit details in a public issue.
2. Open a **private security advisory** at:
   `https://github.com/jayanth36951/VYRA-MUSIC/security/advisories/new`
3. Include:
   - Description of the vulnerability
   - Steps to reproduce
   - Potential impact
   - Any suggested fixes

## Security Best Practices

### For Developers
- **Never commit sensitive files**: API keys, tokens, cookies, signing keystores, and credentials must stay out of version control.
- **Use environment variables / GitHub Secrets**: Release signing uses `KEYSTORE_BASE64`, `STORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD`.
- **Keep dependencies updated** and review pull requests before merging.

### For Users
- **Download only from official releases**: `https://github.com/jayanth36951/VYRA-MUSIC/releases/latest`.
- **Verify updates**: VYRA Update Center verifies package name, higher `versionCode`, SHA-256 checksum, and matching signing certificate before handing off to Android's package installer.
- **Review permissions** in Android App Info.

## Sensitive Files (Must Stay Ignored)
- `local.properties`
- `*.keystore` / `*.jks`
- `secrets.properties`
- `**/assets/po_token.html`

## Data Privacy
See [PRIVACY_POLICY.md](PRIVACY_POLICY.md) for how VYRA Music stores data locally and how to control your privacy settings.
