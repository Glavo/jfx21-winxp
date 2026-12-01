/*
 * Copyright (c) 2026, the OpenJFX contributors. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 *
 * This code is distributed in the hope that it will be useful, but WITHOUT
 * ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or
 * FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License
 * version 2 for more details (a copy is included in the LICENSE file that
 * accompanied this code).
 *
 * You should have received a copy of the GNU General Public License version
 * 2 along with this work; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin St, Fifth Floor, Boston, MA 02110-1301 USA.
 *
 * Please contact Oracle, 500 Oracle Parkway, Redwood Shores, CA 94065 USA
 * or visit www.oracle.com if you need additional information or have any
 * questions.
 */

#include "UiaCore.h"

const UiaCore* UiaCore::api = NULL;

// Called by WinApplication.initIDs before Glass starts dispatching events.
void UiaCore::initialize() {
    const wchar_t filename[] = L"\\UIAutomationCore.dll";
    wchar_t path[MAX_PATH + _countof(filename)];
    UINT length = GetSystemDirectoryW(path, MAX_PATH);
    if (!length || length >= MAX_PATH) {
        return;
    }
    wcscat_s(path, filename);
    HMODULE module = LoadLibraryW(path);
    if (!module) return;

    static UiaCore functions;
    functions.returnRawElementProvider = reinterpret_cast<decltype(returnRawElementProvider)>(
        GetProcAddress(module, "UiaReturnRawElementProvider"));
    functions.clientsAreListening = reinterpret_cast<decltype(clientsAreListening)>(
        GetProcAddress(module, "UiaClientsAreListening"));
    functions.hostProviderFromHwnd = reinterpret_cast<decltype(hostProviderFromHwnd)>(
        GetProcAddress(module, "UiaHostProviderFromHwnd"));
    functions.raiseAutomationEvent = reinterpret_cast<decltype(raiseAutomationEvent)>(
        GetProcAddress(module, "UiaRaiseAutomationEvent"));
    functions.raiseAutomationPropertyChangedEvent = reinterpret_cast<decltype(raiseAutomationPropertyChangedEvent)>(
        GetProcAddress(module, "UiaRaiseAutomationPropertyChangedEvent"));

    if (functions.returnRawElementProvider && functions.clientsAreListening && functions.hostProviderFromHwnd &&
        functions.raiseAutomationEvent && functions.raiseAutomationPropertyChangedEvent) {
        // Keep the module loaded for the lifetime of the provider.
        api = &functions;
    } else {
        FreeLibrary(module);
    }
}
