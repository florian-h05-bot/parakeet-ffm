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

import io.github.jvoiceproject.parakeet.spi.NativeLibraryManifest;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link BaselineCpuLibraryProvider}.
 *
 * @author Florian Hotze - Initial contribution
 */
class BaselineCpuLibraryProviderTest {

    private final BaselineCpuLibraryProvider provider = new BaselineCpuLibraryProvider();

    @Test
    void sharesCpuBackendWithLowerPriorityThanBundledLibrary() {
        assertEquals("cpu", provider.backend());
        assertTrue(provider.priority() < 0, "Must be tried after the bundled CPU library");
    }

    @Test
    void bundledLibrariesRequireNoCpuFeatures() throws IOException {
        for (String platform : List.of("linux-x86-64", "windows-x86-64")) {
            String libraryFileName =
                    platform.startsWith("windows") ? "parakeet.dll" : "libparakeet.so";
            try (InputStream library = provider.openLibrary(platform, libraryFileName)) {
                if (library == null) {
                    continue; // not built locally
                }
                assertTrue(
                        provider.requiredCpuFeatures(platform).isEmpty(),
                        "The "
                                + platform
                                + " library must be a baseline build (-DPARAKEET_X86_64_V3=OFF),"
                                + " but its "
                                + NativeLibraryManifest.FILE_NAME
                                + " requires "
                                + provider.requiredCpuFeatures(platform));
            }
        }
    }

    @Test
    void bundlesNoLibraryForOtherPlatforms() throws IOException {
        for (String platform : List.of("linux-aarch64", "macos-x86-64", "macos-aarch64")) {
            for (String libraryFileName : List.of("libparakeet.so", "libparakeet.dylib")) {
                try (InputStream library = provider.openLibrary(platform, libraryFileName)) {
                    assertNull(library, platform + " is not supported by this add-on");
                }
            }
        }
    }

    @Test
    void hasDescriptiveName() {
        assertNotNull(provider.toString());
        assertEquals("parakeet-ffm-cpu-baseline", provider.toString());
    }
}
