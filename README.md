# NOVA — Smart Money Manager

NOVA is an offline-first Android personal finance app foundation. It stores finance records locally and does not connect to banks, move money, or require an API key.

## Included
- Midnight Black + Electric Blue Compose interface
- Dashboard with balances, income, expenses and recent activity
- Multi-currency accounts
- Income and expense transactions
- Budgets and savings goals
- Analytics summary
- Local password + PIN setup and unlock
- Optional device biometric unlock
- Room/SQLite persistence
- CSV export
- API-ready currency-rate and cloud-sync contracts (not connected; add credentials/endpoints later)
- GitHub Actions Android build workflow

## Build APK
The included GitHub Actions workflow builds a debug APK on pushes to `main` and manual workflow dispatch. Open **Actions → NOVA Android Build** to view the run and download the `NOVA-debug-apk` artifact.

For local Android Studio builds, open this folder as a Gradle project. Android Studio will generate/download the Gradle wrapper if needed; the GitHub workflow uses a hosted Gradle installation.

## Device compatibility
The app targets Android 8.0 (API 26) and newer. It uses Kotlin/JVM and does not package native-only libraries. CI compilation is not a substitute for installing and testing the APK on the target phone.

## Security
The local credential verifier is salted and PBKDF2-hashed; the preference file is encrypted with AndroidX Security Crypto. Biometric unlock is optional and requires device biometric enrollment. This is an app lock, not bank-grade account authentication. Do not store bank passwords, card PINs, or recovery codes in NOVA.

## API integration later
See `app/src/main/java/com/nova/money/network/ApiContracts.kt`. These are contracts only; no remote host, API key, or network request is configured. Configure a trusted backend before enabling cloud sync or exchange-rate fetching.

## Important limitation
This first complete offline build is a personal finance manager. It does not provide real banking, payment processing, deposits, withdrawals, or live bank balances.
