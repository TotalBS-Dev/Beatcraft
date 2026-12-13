package com.beatcraft.interop.unsigned;

@SuppressWarnings("unused")
public final class UShort {
    private final short value;

    public UShort(short value) {
        this.value = value;
    }

    public byte byteValue() {
        return (byte) value;
    }

    public short shortValue() {
        return value;
    }

    public int intValue() {
        return value & 0xFFFF;
    }

    public long longValue() {
        return value & 0xFFFF;
    }
}
