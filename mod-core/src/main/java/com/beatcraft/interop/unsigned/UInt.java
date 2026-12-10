package com.beatcraft.interop.unsigned;

@SuppressWarnings("unused")
public class UInt {
    private final int value;

    public UInt(int value) {
        this.value = value;
    }

    public byte byteValue() {
        return (byte) value;
    }

    public short shortValue() {
        return (short) value;
    }

    public int intValue() {
        return value;
    }

    public long longValue() {
        return ((long) value) & 0xFFFF_FFFFL;
    }

}
