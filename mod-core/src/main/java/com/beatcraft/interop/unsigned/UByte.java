package com.beatcraft.interop.unsigned;


@SuppressWarnings("unused")
public final class UByte {
    private final byte value;

    public UByte(byte value) {
        this.value = value;
    }

    public byte byteValue() {
        return value;
    }

    public short shortValue() {
        return (short) (value & 0xFF);
    }

    public int intValue() {
        return value & 0xFF;
    }

    public long longValue() {
        return value & 0xFF;
    }

}
