/*
 * #%L
 * parakeet-ffm
 * %%
 * Copyright (C) 2026 Contributors to parakeet-ffm
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */
package io.github.jvoiceproject.parakeet.cpu.baseline;

import io.github.jvoiceproject.parakeet.spi.CpuFeature;
import io.github.jvoiceproject.parakeet.spi.NativeLibraryManifest;
import io.github.jvoiceproject.parakeet.spi.NativeLibraryProvider;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Set;

/**
 * Provides the native parakeet library built for the x86-64 SSE4.2 baseline, i.e. without AVX,
 * AVX2, FMA, F16C and BMI2 ({@code -DPARAKEET_X86_64_V3=OFF}).
 *
 * <p>It shares the {@value #BACKEND} backend name with the CPU library bundled with parakeet-ffm,
 * but has a lower {@link #priority() priority}. It is therefore only loaded if the CPU lacks a
 * feature the bundled library requires, also if the backend is forced with {@code
 * -Dparakeet.backend=cpu}.
 *
 * @author Florian Hotze - Initial contribution
 */
public final class BaselineCpuLibraryProvider implements NativeLibraryProvider {

    /** The backend name, the same as the CPU library bundled with parakeet-ffm. */
    public static final String BACKEND = "cpu";

    /**
     * The priority, lower than the one of the CPU library bundled with parakeet-ffm ({@code 0}).
     */
    public static final int PRIORITY = -100;

    /** Creates a new provider; called by {@link java.util.ServiceLoader}. */
    public BaselineCpuLibraryProvider() {}

    @Override
    public String backend() {
        return BACKEND;
    }

    @Override
    public int priority() {
        return PRIORITY;
    }

    @Override
    public InputStream openLibrary(String platform, String libraryFileName) {
        return openResource(platform, libraryFileName);
    }

    private static InputStream openResource(String platform, String fileName) {
        return BaselineCpuLibraryProvider.class.getResourceAsStream(
                "native/" + platform + "/" + fileName);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Read from the {@value NativeLibraryManifest#FILE_NAME} file next to the library; empty for
     * the baseline build.
     */
    @Override
    public Set<CpuFeature> requiredCpuFeatures(String platform) {
        try (InputStream manifest = openResource(platform, NativeLibraryManifest.FILE_NAME)) {
            return NativeLibraryManifest.requiredCpuFeatures(manifest);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public String toString() {
        return "parakeet-ffm-cpu-baseline";
    }
}
