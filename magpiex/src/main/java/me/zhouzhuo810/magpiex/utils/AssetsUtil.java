package me.zhouzhuo810.magpiex.utils;

import android.content.res.AssetManager;

import java.io.IOException;
import java.io.InputStream;

/**
 * assets工具
 *
 * @author zhouzhuo810
 * @date 6/15/21 1:52 PM
 */
public class AssetsUtil {
    
    /**
     * 获取assets文件内容
     *
     * @param path 文件路径
     * @return 内容
     */
    public static String getFileToStringFromAssets(String path) {
        //将json数据变成字符串
        return new String(getFileToByteArrayFromAssets(path));
    }
    
    /**
     * 获取assets文件的字节内容
     *
     * @param path 文件路径
     * @return 内容
     */
    public static byte[] getFileToByteArrayFromAssets(String path) {
        try {
            //获取assets资源管理器
            AssetManager assetManager = BaseUtil.getApp().getAssets();
            InputStream is = assetManager.open(path);
            int size = is.available();
            byte[] bytes = new byte[size];
            int read = is.read(bytes);
            is.close();
            return bytes;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}
