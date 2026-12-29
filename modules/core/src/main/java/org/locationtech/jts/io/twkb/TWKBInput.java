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

import java.io.DataInput;
import java.io.EOFException;
import java.io.IOException;
import java.util.Objects;

/**
 * Single byte reads from an array or a DataInput. Arrays are read directly,
 * without the per-byte cost of a stream.
 */
final class TWKBInput {
    private final byte[] bytes;
    private final DataInput in;
    private int position;

    TWKBInput(byte[] bytes) {
        this.bytes = bytes;
        this.in = null;
    }

    TWKBInput(DataInput in) {
        this.bytes = null;
        this.in = Objects.requireNonNull(in, "DataInput is null");
    }

    byte readByte() throws IOException {
        if (bytes == null) {
            return in.readByte();
        }
        if (position == bytes.length) {
            throw new EOFException();
        }
        return bytes[position++];
    }
}
