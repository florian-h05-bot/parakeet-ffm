#!/bin/bash
set -e

# Ensure we are in the project root
cd "$(dirname "$0")/.."

# Optional build variant (env VARIANT): empty for the CPU library, "vulkan" for the library
# bundled with the parakeet-ffm-vulkan add-on, or "baseline" for the x86-64 SSE4.2 baseline
# library bundled with the parakeet-ffm-cpu-baseline add-on.
VARIANT=${VARIANT:-}
DOCKER_ARGS=()
PLATFORMS=linux/amd64,linux/arm64
case $VARIANT in
    "")
        DOCKERFILE=scripts/Dockerfile
        NATIVE_DIR=parakeet-ffm/src/main/resources/io/github/jvoiceproject/parakeet/native ;;
    vulkan)
        DOCKERFILE=scripts/Dockerfile.vulkan
        NATIVE_DIR=parakeet-ffm-vulkan/src/main/resources/io/github/jvoiceproject/parakeet/vulkan/native ;;
    baseline)
        DOCKERFILE=scripts/Dockerfile
        DOCKER_ARGS=(--build-arg VARIANT=baseline)
        PLATFORMS=linux/amd64
        NATIVE_DIR=parakeet-ffm-cpu-baseline/src/main/resources/io/github/jvoiceproject/parakeet/cpu/baseline/native ;;
    *)
        echo "Unsupported variant: ${VARIANT}"
        exit 1 ;;
esac

echo "Building ${VARIANT:-cpu} native libraries for all supported Linux platforms using Docker..."

# Initialize submodules if not already done
if [ ! -f "src/main/native/parakeet/CMakeLists.txt" ]; then
    echo "Initializing submodules..."
    git submodule update --init --recursive
fi

# Build for the supported platforms
# The --output flag extracts the built libraries from the 'export' stage
# and places them into target/native-export/<os>_<arch> (platform-split=true)
docker buildx build \
    --platform "$PLATFORMS" \
    --target export \
    --output "type=local,dest=target/native-export,platform-split=true" \
    --file "$DOCKERFILE" \
    "${DOCKER_ARGS[@]}" \
    .

# Binaries
if [ -f "target/native-export/linux_amd64/libparakeet.so" ]; then
    mkdir -p $NATIVE_DIR/linux-x86-64
    mv target/native-export/linux_amd64/libparakeet.so target/native-export/linux_amd64/parakeet.properties $NATIVE_DIR/linux-x86-64/
fi
if [ -f "target/native-export/linux_arm64/libparakeet.so" ]; then
    mkdir -p $NATIVE_DIR/linux-aarch64
    mv target/native-export/linux_arm64/libparakeet.so target/native-export/linux_arm64/parakeet.properties $NATIVE_DIR/linux-aarch64/
fi

rm -rf target/native-export

echo "Build complete. Binaries are located in $NATIVE_DIR/"
ls -R $NATIVE_DIR/linux-*
