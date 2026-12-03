package me.zhouzhuo810.magpiex.utils;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.ArrayRes;
import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;
import androidx.core.content.res.ResourcesCompat;
import me.zhouzhuo810.magpiex.R;
import me.zhouzhuo810.magpiex.utils.loadviewhelper.AbsLoadViewHelper;

/**
 * 常用方法简化
 *
 * @author zhouzhuo810
 */
public class SimpleUtil {
    
    /**
     * 缩放View
     *
     * @param v 要缩放的View
     */
    public static void scaleView(View v) {
        ScreenAdapterUtil.getInstance().loadView(v);
    }
    
    /**
     * 重置缩放
     */
    public static void resetScale(Context context) {
        ScreenAdapterUtil.getInstance().reset(context);
    }

    /**
     * 设置运行期的全局字体缩放倍数（默认 1）。
     * <p>
     * 只影响 isFontSize = true 的换算（即 {@link #getScaledValue(int, boolean)}、
     * {@link #getScaledValue(float, boolean)} 等）以及 {@link #scaleView(View)} 对文字大小的缩放，
     * 不影响宽高、padding、margin 等尺寸。
     * <p>
     * 设置后，新生成并经过 scaleView 的 View 会直接按新倍数缩放；
     * 已经缩放过的 View 可调用 {@link #rescaleFontSize(View, float)} 重新缩放。
     *
     * @param fontScale 字体缩放倍数，必须 &gt; 0，否则忽略
     */
    public static void setFontScale(float fontScale) {
        AbsLoadViewHelper helper = ScreenAdapterUtil.getInstance();
        if (helper == null) {
            return;
        }
        helper.setFontScale(fontScale);
    }

    /**
     * 获取运行期设置的全局字体缩放倍数
     *
     * @return 字体缩放倍数，默认 1
     */
    public static float getFontScale() {
        AbsLoadViewHelper helper = ScreenAdapterUtil.getInstance();
        return helper == null ? 1f : helper.getFontScale();
    }

    /**
     * 按当前字体缩放倍数，重新缩放一个已经缩放过的 View 树中的文字大小。
     * <p>
     * 只调整已缩放过的 TextView 的 textSize（按 新倍数 / 旧倍数 等比缩放），
     * 不改变宽高、padding、margin，也不会清除已缩放标记，因此可以重复调用。
     *
     * @param v        已经缩放过的 View（可以是 ViewGroup）
     * @param oldScale 该 View 之前缩放时使用的字体倍数
     */
    public static void rescaleFontSize(View v, float oldScale) {
        rescaleFontSize(v, oldScale, getFontScale());
    }

    /**
     * 按指定的字体缩放倍数，重新缩放一个已经缩放过的 View 树中的文字大小。
     *
     * @param v        已经缩放过的 View（可以是 ViewGroup）
     * @param oldScale 该 View 之前缩放时使用的字体倍数
     * @param newScale 新的字体倍数
     */
    public static void rescaleFontSize(View v, float oldScale, float newScale) {
        if (v == null || oldScale <= 0 || newScale <= 0 || oldScale == newScale) {
            return;
        }
        AbsLoadViewHelper helper = ScreenAdapterUtil.getInstance();
        if (helper == null) {
            return;
        }
        float ratio = newScale / oldScale;
        rescaleFontSizeInner(v, helper, ratio);
    }

    private static void rescaleFontSizeInner(View v, AbsLoadViewHelper helper, float ratio) {
        if (v == null) {
            return;
        }
        // 只处理被 scaleView 缩放过的 View，避免误改业务代码里手动设置过大小的文字
        if (hasScaled(v)) {
            helper.rescaleFontSize(v, ratio);
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                rescaleFontSizeInner(vg.getChildAt(i), helper, ratio);
            }
        }
    }
    
    /**
     * 缩放值自动（默认）- int
     *
     * @param px 原来值
     * @return 缩放后的值，根据screen_adapt_type决定按宽度还是高度
     */
    public static int getScaledValue(int px) {
        return ScreenAdapterUtil.getInstance().getScaledValue(px, false);
    }
    
    /**
     * 缩放值自动（默认）- int
     *
     * @param px         原来值
     * @param isFontSize 是否是字体，如果是，会x配置里的字体缩放倍数
     * @return 缩放后的值，根据screen_adapt_type决定按宽度还是高度
     */
    public static int getScaledValue(int px, boolean isFontSize) {
        return ScreenAdapterUtil.getInstance().getScaledValue(px, isFontSize);
    }
    
    
    /**
     * 缩放值自动（默认）- float
     *
     * @param px         原来值
     * @param isFontSize 是否是字体，如果是，会x配置里的字体缩放倍数
     * @return 缩放后的值，根据screen_adapt_type决定按宽度还是高度
     */
    public static float getScaledValue(float px, boolean isFontSize) {
        return ScreenAdapterUtil.getInstance().getScaledValue(px, isFontSize);
    }
    
    /**
     * 缩放值自动（默认）- float
     *
     * @param px 原来值
     * @return 缩放后的值，根据screen_adapt_type决定按宽度还是高度
     */
    public static float getScaledValue(float px) {
        return ScreenAdapterUtil.getInstance().getScaledValue(px, false);
    }
    
    /**
     * 缩放值自动（默认）- int
     *
     * @param px         原来值
     * @param horizontal 是否水平方向
     * @param isFontSize 是否是字体，如果是，会x配置里的字体缩放倍数
     * @return 缩放后的值，根据screen_adapt_type决定按宽度还是高度
     */
    public static int getScaledValue(int px, boolean horizontal, boolean isFontSize) {
        return ScreenAdapterUtil.getInstance().getScaledValue(px, horizontal, isFontSize);
    }
    
    
    /**
     * 缩放值自动（默认）- float
     *
     * @param px         原来值
     * @param horizontal 是否水平方向
     * @param isFontSize 是否是字体，如果是，会x配置里的字体缩放倍数
     * @return 缩放后的值，根据screen_adapt_type决定按宽度还是高度
     */
    public static float getScaledValue(float px, boolean horizontal, boolean isFontSize) {
        return ScreenAdapterUtil.getInstance().getScaledValue(px, horizontal, isFontSize);
    }
    
    /**
     * 缩放值 - int
     *
     * @param px 原来值
     * @return 缩放后的值
     */
    public static int getScaledValueByWidth(int px) {
        return ScreenAdapterUtil.getInstance().getScaledValueByWidth(px, false);
    }
    
    /**
     * 缩放值 - int
     *
     * @param px         原来值
     * @param isFontSize 是否是字体，如果是，会x配置里的字体缩放倍数
     * @return 缩放后的值
     */
    public static int getScaledValueByWidth(int px, boolean isFontSize) {
        return ScreenAdapterUtil.getInstance().getScaledValueByWidth(px, isFontSize);
    }
    
    /**
     * 缩放值 - float
     *
     * @param px         原来值
     * @param isFontSize 是否是字体，如果是，会x配置里的字体缩放倍数
     * @return 缩放后的值
     */
    public static float getScaledValueByWidth(float px, boolean isFontSize) {
        return ScreenAdapterUtil.getInstance().getScaledValueByWidth(px, isFontSize);
    }
    
    
    /**
     * 缩放值 - float
     *
     * @param px 原来值
     * @return 缩放后的值
     */
    public static float getScaledValueByWidth(float px) {
        return ScreenAdapterUtil.getInstance().getScaledValueByWidth(px, false);
    }
    
    /**
     * 缩放值按高度 - int
     *
     * @param px 原来值
     * @return 缩放后的值
     */
    public static int getScaledValueByHeight(int px) {
        return ScreenAdapterUtil.getInstance().getScaledValueByHeight(px, false);
    }
    
    /**
     * 缩放值按高度 - int
     *
     * @param px         原来值
     * @param isFontSize 是否是字体，如果是，会x配置里的字体缩放倍数
     * @return 缩放后的值
     */
    public static int getScaledValueByHeight(int px, boolean isFontSize) {
        return ScreenAdapterUtil.getInstance().getScaledValueByHeight(px, isFontSize);
    }
    
    /**
     * 缩放值按高度 - float
     *
     * @param px 原来值
     * @return 缩放后的值
     */
    public static float getScaledValueByHeight(float px) {
        return ScreenAdapterUtil.getInstance().getScaledValueByHeight(px, false);
    }
    
    /**
     * 缩放值按高度 - float
     *
     * @param px         原来值
     * @param isFontSize 是否是字体，如果是，会x配置里的字体缩放倍数
     * @return 缩放后的值
     */
    public static float getScaledValueByHeight(float px, boolean isFontSize) {
        return ScreenAdapterUtil.getInstance().getScaledValueByHeight(px, isFontSize);
    }
    
    /**
     * 设置文字字体大小
     *
     * @param tv         TextView
     * @param textSizePx 设计图的px值。
     */
    public static void setTextSizeInPx(TextView tv, float textSizePx) {
        if (tv != null) {
            tv.setTextSize(TypedValue.COMPLEX_UNIT_PX, getScaledValue(textSizePx, true));
        }
    }
    
    /**
     * 设置缩放Tag，如果true，则说明此View已经被缩放过了，则不会再次缩放。
     *
     * @param view     View
     * @param hasScale 是否已经缩放
     */
    public static void setScaleTag(View view, boolean hasScale) {
        if (view == null) {
            return;
        }
        view.setTag(R.id.view_scale_tag, hasScale);
    }
    
    /**
     * 判断View是否被缩放过
     *
     * @param view View
     */
    public static boolean hasScaled(View view) {
        if (view == null) {
            return false;
        }
        Object tag = view.getTag(R.id.view_scale_tag);
        return tag instanceof Boolean && (Boolean) tag;
    }
    
    /**
     * 获取字符串资源
     *
     * @param resId 资源ID
     * @return 字符串
     */
    public static String getString(@StringRes int resId) {
        return BaseUtil.getApp().getString(resId);
    }
    
    /**
     * 获取颜色资源
     *
     * @param resId 资源ID
     * @return 颜色值
     */
    public static int getColor(@ColorRes int resId) {
        return ResourcesCompat.getColor(BaseUtil.getApp().getResources(), resId, BaseUtil.getApp().getTheme());
    }
    
    public static Drawable getDrawable(@DrawableRes int resId) {
        return ResourcesCompat.getDrawable(BaseUtil.getApp().getResources(), resId, BaseUtil.getApp().getTheme());
    }
    
    /**
     * 获取字符串数组资源
     *
     * @param resId 资源ID
     * @return 字符串数组
     */
    public static String[] getStringArray(@ArrayRes int resId) {
        return BaseUtil.getApp().getResources().getStringArray(resId);
    }
    
    /**
     * 获取assets文件夹中的字体
     *
     * @param path 路径，如fonts/xxx.ttf
     * @return Typeface对象，没有则返回null
     */
    public static Typeface getFontFromAssets(String path) {
        return FontUtil.getTypeFaceFromAssets(path);
    }
    
    /**
     * 获取assets文件夹中的文件的字符串内容
     *
     * @param path 路径，如json/test.json
     * @return 文件内容字符串
     */
    public static String getFileContentFromAssets(String path) {
        return AssetsUtil.getFileToStringFromAssets(path);
    }
    
    /**
     * 格式化浮点数为字符串
     *
     * @param f 浮点数
     * @param n 保留小数位
     * @return 字符串
     */
    public static String formatFloatWithDecimal(float f, int n) {
        return NumberUtil.formatFloatWithDecimal(f, n);
    }
    
    /**
     * 沉浸式状态栏
     * 在setContentView()之后调用
     *
     * @param activity Activity
     * @param darkFont 状态栏字体是否黑色
     */
    public static void transparentStatusBar(Activity activity, boolean darkFont) {
        if (activity == null) {
            return;
        }
        //当FitsSystemWindows设置 true 时，会在屏幕最上方预留出状态栏高度的 padding
        StatusBarUtil.setRootViewFitsSystemWindows(activity, true);
        //设置状态栏透明
        StatusBarUtil.setTranslucentStatus(activity);
        //一般的手机的状态栏文字和图标都是白色的, 可如果你的应用也是纯白色的, 或导致状态栏文字看不清
        //所以如果你是这种情况,请使用以下代码, 设置状态使用深色文字图标风格, 否则你可以选择性注释掉这个if内容
        if (!StatusBarUtil.setStatusBarDarkTheme(activity, darkFont)) {
            //如果不支持设置深色风格 为了兼容总不能让状态栏白白的看不清, 于是设置一个状态栏颜色为半透明,
            //这样半透明+白=灰, 状态栏的文字能看得清
            StatusBarUtil.setStatusBarColor(activity, 0x55000000);
        }
    }
}
