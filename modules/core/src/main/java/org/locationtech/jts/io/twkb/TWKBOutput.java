/*
 * Copyright (c) 2026 Andrea Aime and others
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * and Eclipse Distribution License v. 1.0 which accompanies this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v20.html
 * and the Eclipse Distribution License is available at
 *
 * http://www.eclipse.org/org/documents/edl-v10.php.
 */
package org.locationtech.jts.io.twkb;

import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;

/**
 * Single byte writes to a growing array or a DataOutput. Arrays are written directly,
 * without the per-byte cost of a stream.
 */
final class TWKBOutput {
    private byte[] bytes;
    private final DataOutput out;
    private int size;

    TWKBOutput() {
        this.bytes = new byte[64];
        this.out = null;
    }

    TWKBOutput(DataOutput out) {
        this.bytes = null;
        this.out = Objects.requireNonNull(out, "DataOutput is null");
    }

    void writeByte(int b) throws IOException {
        if (bytes == null) {
            out.writeByte(b);
            return;
        }
        if (size == bytes.length) {
            bytes = Arrays.copyOf(bytes, 2 * size);
        }
        bytes[size++] = (byte) b;
    }

    /** Appends the content of an array based output. */
    void write(TWKBOutput buffer) throws IOException {
        if (bytes == null) {
            out.write(buffer.bytes, 0, buffer.size);
            return;
        }
        if (buffer.size > bytes.length - size) {
            bytes = Arrays.copyOf(bytes, Math.max(2 * size, size + buffer.size));
        }
        System.arraycopy(buffer.bytes, 0, bytes, size, buffer.size);
        size += buffer.size;
    }

    int size() {
        return size;
    }

    byte[] toByteArray() {
        return Arrays.copyOf(bytes, size);
    }
}
