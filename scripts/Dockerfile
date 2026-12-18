# syntax=docker/dockerfile:1

FROM ubuntu:20.04 AS native-builder
ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update && apt-get install -y --no-install-recommends \
    ca-certificates \
    build-essential \
    git \
    curl

# Add Kitware repo for newer CMake version
RUN curl -s https://apt.kitware.com/kitware-archive.sh | bash -s
RUN apt-get update && apt-get install -y --no-install-recommends cmake

RUN rm -rf /var/lib/apt/lists/*

WORKDIR /workspace

COPY .git .git
COPY .gitmodules .gitmodules
COPY pom.xml .
COPY scripts/build_linux.sh .
COPY src src

ARG TARGETARCH
# Optional build variant, see build_linux.sh: empty for the CPU library bundled with parakeet-ffm,
# or "baseline" for the x86-64 SSE4.2 baseline library of the parakeet-ffm-cpu-baseline add-on.
# Both use this image, so they require the same GLIBC version.
ARG VARIANT=""

RUN TARGETARCH=${TARGETARCH} VARIANT=${VARIANT} ./build_linux.sh

# Collect the library and its parakeet.properties from the variant's resource directory
RUN mkdir /export \
    && find parakeet-ffm*/src/main/resources -path '*/native/linux-*' \
        \( -name libparakeet.so -o -name parakeet.properties \) -exec cp {} /export/ \; \
    && ls -l /export && test -f /export/libparakeet.so && test -f /export/parakeet.properties

# Stage 2: Export binaries
FROM scratch AS export
COPY --from=native-builder /export/ /
