package me.zhouzhuo810.magpiex.utils;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;

/**
 * 跳转应用市场评分
 *
 * @author zhouzhuo810
 * @date 6/15/21 1:48 PM
 */
public class AppStoreRemarkUtils {
    
    /**
     * 跳转到app详情界面
     *
     * @param appPkg      App的包名
     * @param marketPkg   应用商店包名 ,如果为""则由系统弹出应用商店列表供用户选择,否则调转到目标市场的应用详情界面，某些应用商店可能会失败
     * @param noStoreHint 无可用应用商店时的提示文字
     */
    public static void launchAppDetail(String appPkg, String marketPkg, String noStoreHint) {
        try {
            if (TextUtils.isEmpty(appPkg)) {
                return;
            }
            Uri uri = Uri.parse("market://details?id=" + appPkg);
            Intent intent = new Intent(Intent.ACTION_VIEW, uri);
            if (!TextUtils.isEmpty(marketPkg)) {
                intent.setPackage(marketPkg);
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            BaseUtil.getApp().startActivity(intent);
        } catch (Exception e) {
            e.printStackTrace();
            ToastUtil.showShortToast(noStoreHint == null ? "未检测到支持评论的应用商店~" : noStoreHint);
        }
    }
    
    /**
     * 获取当前手机系统对应的默认应用商店名称
     *
     * @return 没有匹配则返回null
     */
    public static String getDefStorePackageName() {
        String manufacturer = Build.MANUFACTURER;
        String pgk = null;
        if (manufacturer != null) {
            switch (manufacturer.toLowerCase()) {
                case "huawei":
                    pgk = "com.huawei.appmarket";
                    break;
                case "xiaomi":
                    pgk = "com.xiaomi.market";
                    break;
                case "oppo":
                    pgk = "com.oppo.market";
                    break;
                case "vivo":
                    pgk = "com.bbk.appstore";
                    break;
            }
        }
        return pgk;
    }
}
