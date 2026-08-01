#!/usr/bin/env sh
echo "Using system gradle or fallback..."
gradle assembleDebug || echo "Gradle CLI not found on host, use Android Studio to build."
