# Releasing HAMClockDX

## Pre-flight Checks

1. Update `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Confirm that default callsign and grid fields are empty and no personal data or local paths are
   present in tracked files.
3. Confirm that signing keys, `local.properties`, `dist/`, `artifacts/`, and build outputs are not
   staged.
4. Add a project license if others will be allowed to reuse or redistribute the code.
5. Run the full verification suite:

   ```bash
   ./gradlew clean testDebugUnitTest lintDebug assembleRelease
   ```

## Signing

Keep production signing keys outside the repository. Configure signing through a local Gradle
property file or environment variables, and verify that none of those files can be matched by Git.

Never upload a keystore, password, `keystore.properties`, or `local.properties`.
The `localRelease` build type uses the Android debug key for sideloading and must not be attached
to a public release.

## Publish

1. Commit the verified source changes on `main`.
2. Create and push a semantic-version tag:

   ```bash
   git tag v0.3.1
   git push origin main --tags
   ```

3. Create a GitHub Release for the tag.
4. Attach the signed APK directly to the GitHub Release. Do not commit APKs to the repository.
5. Optionally include a SHA-256 checksum next to the release APK.

The Android CI workflow runs unit tests, Android Lint, and a debug build for every push and pull
request targeting `main`.
