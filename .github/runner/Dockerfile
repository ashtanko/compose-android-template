# syntax=docker/dockerfile:1
# The GitHub Actions runner on the owner's PC (.github/runner/README.md). Jobs run as the image's unprivileged `runner` user and see only
# the container's named volumes, never the host's home directory.
FROM ghcr.io/actions/actions-runner:2.338.2@sha256:6d0b2d80d80f143f77dcb676e50920100bbb547e39e883454d57f45ab8c31300

USER root

# What GitHub's ubuntu image has and the workflows use: gcc and make, ripgrep for the docs check, python3 for the localization check, and unzip, zip and xz for Gradle and the Android SDK downloads.
RUN apt-get update \
    && apt-get install --yes --no-install-recommends build-essential file make python3 ripgrep unzip xz-utils zip \
    && rm -rf /var/lib/apt/lists/*

# The GitHub CLI, which the workflows call (release and issue steps).
# A pinned release, checked against the sums in its gh_<version>_checksums.txt.
ARG GH_VERSION=2.105.0
ARG GH_SHA256_AMD64=79e7ab5db738c48777b696e374f8b428f0647debfb424f44d2f426370407fe2f
ARG GH_SHA256_ARM64=b1278c75107423d818f1937fd92cafc9e5e9b606631568f68d7fb816f5885a02
ARG TARGETARCH
RUN set -eu; \
    case "$TARGETARCH" in \
        amd64) sum="$GH_SHA256_AMD64" ;; \
        arm64) sum="$GH_SHA256_ARM64" ;; \
        *) echo "no gh checksum for $TARGETARCH" >&2; exit 1 ;; \
    esac; \
    archive="gh_${GH_VERSION}_linux_${TARGETARCH}.tar.gz"; \
    curl -fsSL -o "/tmp/$archive" "https://github.com/cli/cli/releases/download/v${GH_VERSION}/$archive"; \
    echo "$sum  /tmp/$archive" | sha256sum --check --strict -; \
    tar -xzf "/tmp/$archive" -C /usr/local --strip-components=1 "gh_${GH_VERSION}_linux_${TARGETARCH}/bin/gh"; \
    rm "/tmp/$archive"; \
    gh --version

# The Android Gradle Plugin downloads the platforms and build tools it needs
# (android.builder.sdk.download in .github/ci-gradle.properties) once their licenses are accepted.
# These are the SDK's own license hashes, as sdkmanager --licenses writes them.
ENV ANDROID_HOME=/opt/android-sdk \
    ANDROID_SDK_ROOT=/opt/android-sdk
RUN mkdir -p "$ANDROID_HOME/licenses" \
    && printf '\n24333f8a63b6825ea9c5514f83c2829b004d1fee' > "$ANDROID_HOME/licenses/android-sdk-license" \
    && printf '\n84831b9409646a918e30573bab4c9c91346d8abd' > "$ANDROID_HOME/licenses/android-sdk-preview-license"

# Each directory below is a named volume in compose.yaml; creating it here, owned by runner, gives
# the volume that owner when Docker first fills it.
RUN install -d -o runner -g runner /runner-state /home/runner/_work /home/runner/.gradle /home/runner/.cache \
    && chown -R runner:runner "$ANDROID_HOME"

COPY --chmod=0755 entrypoint.sh /usr/local/bin/compose-android-template-runner

USER runner
WORKDIR /home/runner
ENTRYPOINT ["/usr/local/bin/compose-android-template-runner"]
