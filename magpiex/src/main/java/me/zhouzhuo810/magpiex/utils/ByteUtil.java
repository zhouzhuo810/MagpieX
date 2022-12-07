package me.zhouzhuo810.magpiex.utils;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.Charset;

/**
 * Created by zz on 2016/11/10.
 */
public class ByteUtil {
    
    /**
     * byte[] to string,  for print byte[].
     *
     * @param bytes byte[]
     * @return string str
     */
    public static String byteArrayToString(byte[] bytes) {
        String a = "";
        for (byte aByte : bytes) {
            a = a + " " + byteToHexString(aByte);
        }
        return a;
    }
    
    /**
     * byte to decimal string
     *
     * @param b byte , like 0x0A
     * @return decimal stirng , like 10
     */
    public static String byteToDecimalString(byte b) {
        return Integer.parseInt(byteToHexString(b), 16) + "";
    }
    
    /**
     * decimal string to byte
     *
     * @param decimalStr decimalStr , like 10
     * @return byte, like 0x0A
     */
    public static byte decStringToByte(String decimalStr) {
        int value = Integer.parseInt(decimalStr);
        return (byte) value;
    }
    
    /**
     * byte to hexString, 0x2B to 2B
     *
     * @param b byte
     * @return hexString
     */
    public static String byteToHexString(byte b) {
        String hex = Integer.toHexString(b & 0xFF);
        if (hex.length() == 1) {
            hex = '0' + hex;
        }
        return hex;
    }
    
    /**
     * byte[] to int
     *
     * @param bytes byte[] length = 4
     * @return int
     */
    public static int byteArrayToInt(byte[] bytes) {
        int res = 0;
        for (int i = 0; i < bytes.length; i++) {
            res += (bytes[i] & 0xff) << i * 8;
        }
        return res;
    }
    
    /**
     * int to byte[]
     *
     * @param value int
     * @return byte[] length = 4
     */
    public static byte[] intToBytes(int value) {
        byte[] src = new byte[4];
        src[3] = (byte) ((value >> 24) & 0xFF);
        src[2] = (byte) ((value >> 16) & 0xFF);
        src[1] = (byte) ((value >> 8) & 0xFF);
        src[0] = (byte) (value & 0xFF);
        return src;
    }
    
    /**
     * short to int
     *
     * @param s short
     * @return byte[] length = 2
     */
    public static byte[] shortToByteArray(short s) {
        byte[] targets = new byte[2];
        for (int i = 0; i < 2; i++) {
            int offset = (targets.length - 1 - i) * 8;
            targets[i] = (byte) ((s >>> offset) & 0xff);
        }
        return targets;
    }
    
    public static byte[] stringToBytes(String str, int strLen) {
        if (strLen == 0) {
            return null;
        }
        int length = str.length();
        int size = length / strLen;
        int left = length % strLen;
        int start = 0;
        byte[] newBytes = new byte[0];
        for (int i = 0; i < size; i++) {
            byte[] bytes = stringToBytes(str, start, strLen);
            newBytes = appendBytes(newBytes, bytes);
            start += strLen;
        }
        if (left > 0) {
            byte[] bytes = stringToBytes(str, start, left);
            newBytes = appendBytes(newBytes, bytes);
        }
        return newBytes;
    }
    
    private static byte[] stringToBytes(String str, int start, int length) {
        String substring = str.substring(start, start + length);
        return substring.getBytes(Charset.forName("utf-8"));
    }
    
    private static byte[] appendBytes(byte[] old, byte[] news) {
        byte[] bytes = new byte[old.length + news.length];
        if (old.length > 0) {
            System.arraycopy(old, 0, bytes, 0, old.length);
        }
        System.arraycopy(news, 0, bytes, old.length, news.length);
        return bytes;
    }
    
    /**
     * 提取数组指定范围的字节
     */
    public static byte[] getSubBytes(byte[] bytes, int start, int end) {
        if (bytes == null) {
            return null;
        }
        if (start < 0 || start >= bytes.length) {
            return null;
        }
        if (end < 0 || end >= bytes.length) {
            return null;
        }
        if (start > end) {
            return null;
        }
        byte[] newBytes = new byte[end - start + 1];
        if (end + 1 - start >= 0)
            System.arraycopy(bytes, start, newBytes, 0, end + 1 - start);
        return newBytes;
    }
    
    /**
     * 获取指定字节数组的前面非0x00的数组
     *
     * @param bytes 字节数组
     * @return 字节数组
     */
    public static byte[] getBytesNonZero(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        int count = 0;
        for (int i = bytes.length - 1; i >= 0; i--) {
            byte aByte = bytes[i];
            if (aByte != 0x0) {
                count = i + 1;
                break;
            }
        }
        if (count == 0) {
            return null;
        }
        byte[] newBytes = new byte[count];
        System.arraycopy(bytes, 0, newBytes, 0, count);
        return newBytes;
    }
    
    /**
     * byte数组转成long
     *
     * @return long
     */
    public static long bytesToLong(byte[] bytes) {
        long s = 0;
        long s0 = bytes[0] & 0xff;// 最低位
        long s1 = bytes[1] & 0xff;
        long s2 = bytes[2] & 0xff;
        long s3 = bytes[3] & 0xff;
        long s4 = bytes[4] & 0xff;// 最低位
        long s5 = bytes[5] & 0xff;
        long s6 = bytes[6] & 0xff;
        long s7 = bytes[7] & 0xff;
        
        // s0不变
        s1 <<= 8;
        s2 <<= 16;
        s3 <<= 24;
        s4 <<= 8 * 4;
        s5 <<= 8 * 5;
        s6 <<= 8 * 6;
        s7 <<= 8 * 7;
        s = s0 | s1 | s2 | s3 | s4 | s5 | s6 | s7;
        return s;
    }
    
    /**
     * 字节数组转Short
     *
     * @param bytes 字节数组
     * @return short
     */
    public static short bytesToShort(byte[] bytes) {
        return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).getShort();
    }
    
}
