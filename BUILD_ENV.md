# Local build environment (set up 2026-12-10)

- JDK: OpenJDK 17.0.21.1 (apt `openjdk-17-jdk`), JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64
- Android SDK: /home/hatch/Android/Sdk
  - cmdline-tools/latest (13114758), platform-tools, platforms/android-34, build-tools/34.0.0
  - env file: /home/hatch/Android/Sdk/env.sh (sets JAVA_HOME, ANDROID_HOME, PATH)
- Gradle: /home/hatch/gradle/gradle-8.7 (downloaded by curl; the wrapper cannot
  download it itself in this sandbox — see blocker below)
- Gradle user home is /root/.gradle (Java user.home for root), NOT /home/hatch/.gradle.
  Proxy + truststore settings live in /root/.gradle/gradle.properties and
  /root/.gradle/egress-truststore.p12 (egress CA from /run/hatch/egress-tls/hatch-egress-ca.pem).
- SDK packages were installed by downloading the zips with curl (sdkmanager's own
  network calls fail in this sandbox) and unzipping into the SDK tree; licences
  written to /home/hatch/Android/Sdk/licenses/android-sdk-license.

## Blocker (2026-12-10): Gradle daemon cannot communicate

`gradle assembleDebug` always fails with:
`Could not receive a message from the daemon` / `Unexpected type tag 109 found.`

Root cause, proven by a minimal Java loopback test: the sandbox intercepts
outbound TCP connections made by Java processes and answers them with:
"muse: Other TCP connections is turned off for this assistant. To allow it,
ask the user to open Muse settings -> Permissions -> Direct network protocols
and switch other_tcp from Deny to Ask."
('m' = byte 109, the "unexpected type tag".) Python and curl loopback
connections work fine; only Java clients are intercepted, so the Gradle
client can never talk to its daemon (loopback TCP), even with --no-daemon.

Fix: user switches other_tcp from Deny to Ask in Muse settings, then re-run:
  source /home/hatch/Android/Sdk/env.sh
  cd /home/hatch/workspace/arabic-bible-android
  /home/hatch/gradle/gradle-8.7/bin/gradle assembleDebug
(or ./gradlew, once the wrapper distribution is placed in the wrapper dists cache)
