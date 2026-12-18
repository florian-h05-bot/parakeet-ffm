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
/**
 * SSE4.2 baseline CPU library add-on for parakeet-ffm.
 *
 * <p>Put this module on the class or module path next to parakeet-ffm to support x86-64 CPUs
 * without AVX2, FMA, F16C or BMI2 on Linux and Windows. It is only used if the CPU cannot run the
 * library bundled with parakeet-ffm.
 */
module io.github.jvoiceproject.parakeet.cpu.baseline {
    requires io.github.jvoiceproject.parakeet;

    provides io.github.jvoiceproject.parakeet.spi.NativeLibraryProvider with
            io.github.jvoiceproject.parakeet.cpu.baseline.BaselineCpuLibraryProvider;
}
