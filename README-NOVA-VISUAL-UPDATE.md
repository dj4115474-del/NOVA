# NOVA Visual + Build Fix Update

Add this update to the existing `android-app` branch. It does not replace or delete the PHP project on `main`.

## Included
- NOVA launcher icon PNGs at mdpi, hdpi, xhdpi, xxhdpi and xxxhdpi densities.
- Round launcher icon variants.
- NOVA splash-screen artwork.
- Android splash theme resources.
- Updated launcher manifest configuration.
- A patch script that adds the splash dependency, installs the splash screen at activity startup, and places the NOVA icon in the in-app header.
- GitHub Actions workflow updated to `android-actions/setup-android@v4`. The previous v3 action attempted to install the deprecated Android SDK `tools` package, which Google no longer provides. The current v4 action defaults to `platform-tools` and no longer requests `tools`.

## Apply
1. Download this ZIP into your phone's Download folder.
2. In Termux, run:
   `cd ~/NOVA && unzip -o ~/storage/shared/Download/NOVA-Visual-Update.zip -d .`
3. Run:
   `python apply-visual-update.py`
4. Check:
   `python -m py_compile apply-visual-update.py`
   `git diff --check`
5. Review the diff, then commit and push from branch `android-app`.

## Build verification
The workflow will run on pushes to `android-app` and upload `NOVA-debug-apk` if compilation succeeds. This ZIP has not been compiled on a GitHub runner yet; do not treat it as a verified APK until Actions passes.
