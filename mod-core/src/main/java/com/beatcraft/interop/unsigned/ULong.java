package com.beatcraft.interop.unsigned;

@SuppressWarnings("unused")
public class ULong {
    private final long value;

    public ULong(long value) {
        this.value = value;
    }

    public byte byteValue() {
        return (byte) value;
    }

    public short shortValue() {
        return (short) value;
    }

    public int intValue() {
        return (int) value;
    }

    public long longValue() {
        return value;
    }

}
