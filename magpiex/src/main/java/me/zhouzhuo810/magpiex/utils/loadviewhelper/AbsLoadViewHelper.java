package me.zhouzhuo810.magpiex.utils.loadviewhelper;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import me.zhouzhuo810.magpiex.utils.BaseUtil;
import me.zhouzhuo810.magpiex.utils.SimpleUtil;
import me.zhouzhuo810.magpiex.utils.conversion.IConversion;
import me.zhouzhuo810.magpiex.utils.conversion.SimpleConversion;


/**
 * 屏幕适配工具抽象类
 *
 * @author zhouzhuo810
 * @date 6/15/21 1:43 PM
 */
public abstract class AbsLoadViewHelper implements ILoadViewHelper {
    
    /**
     * 是否禁用屏幕适配，避免频繁调用 BaseUtil.isScreenAdaptEnable 方法。
     */
    protected boolean disableAdapt;
    protected int screenOrientation;
    protected float actualDensity;
    protected float actualDensityDpi;
    protected float actualWidth;
    protected float actualHeight;
    
    protected String adaptType;
    
    protected int designWidth;
    protected int designHeight;
    protected int designDpi;
    /**
     * Manifest 中配置的全局字体倍数（font_size），编译期固定。
     */
    protected float fontSize;
    /**
     * 运行期设置的全局字体缩放倍数，与 {@link #fontSize} 相乘后生效，默认 1。
     */
    protected float fontScale = 1f;
    protected String unit;
    
    public AbsLoadViewHelper(Context context, String adaptType, int designWidth, int designHeight, int designDpi, float fontSize, String unit) {
        this.adaptType = adaptType;
        this.designWidth = designWidth;
        this.designHeight = designHeight;
        this.designDpi = designDpi;
        this.fontSize = fontSize;
        this.unit = unit;
        this.disableAdapt = !BaseUtil.isScreenAdaptEnable();
        setActualParams(context);
    }

    /**
     * 获取运行期设置的全局字体缩放倍数
     *
     * @return 字体缩放倍数，默认 1
     */
    public float getFontScale() {
        return fontScale;
    }

    /**
     * 设置运行期的全局字体缩放倍数，只影响 isFontSize = true 的换算（即文字大小），
     * 不影响宽高、padding、margin 等尺寸。
     * <p>
     * 设置后，新生成并经过 scaleView 的 View 会直接按新倍数缩放；
     * 已经缩放过的 View 需要调用 {@link #rescaleFontSize(View, float)} 重新缩放。
     *
     * @param fontScale 字体缩放倍数，必须 &gt; 0，否则忽略
     */
    public void setFontScale(float fontScale) {
        if (fontScale <= 0 || Float.isNaN(fontScale)) {
            return;
        }
        this.fontScale = fontScale;
    }
    
    /**
     * 按比例重新缩放一个已经缩放过的 View 的文字大小。
     * 只处理 TextView 的 textSize，不改变宽高、padding、margin，也不会清除已缩放标记。
     *
     * @param view  已经缩放过的 View
     * @param ratio 缩放比例（新字体倍数 / 旧字体倍数）
     */
    public void rescaleFontSize(View view, float ratio) {
        if (view == null || ratio <= 0 || Float.isNaN(ratio) || ratio == 1f) {
            return;
        }
        if (view instanceof TextView) {
            TextView textView = (TextView) view;
            textView.setTextSize(TypedValue.COMPLEX_UNIT_PX, textView.getTextSize() * ratio);
        }
    }
    
    public void reset(Context context) {
        setActualParams(context);
    }
    
    private void setActualParams(Context context) {
        float[] actualScreenInfo = ActualScreen.screenInfo(context);
        if (actualScreenInfo != null && actualScreenInfo.length == 5) {
            screenOrientation = (int) actualScreenInfo[0];
            actualWidth = actualScreenInfo[1];
            actualHeight = actualScreenInfo[2];
            actualDensity = actualScreenInfo[3];
            actualDensityDpi = actualScreenInfo[4];
        }
        this.disableAdapt = !BaseUtil.isScreenAdaptEnable();
    }
    
    /**
     * 不建议使用此方法，推荐使用{@link me.zhouzhuo810.magpiex.utils.SimpleUtil#scaleView(View)}方法。
     *
     * @param view 要缩放的View
     */
    @Deprecated
    public void loadView(View view) {
        if (disableAdapt) {
            // 屏幕适配已禁用（如平板）：不做尺寸适配，只让运行期字体倍数对文字大小生效
            loadFontSizeOnly(view);
            return;
        }
        loadView(view, new SimpleConversion());
    }
    
    public final void loadView(View view, IConversion conversion) {
        if (disableAdapt) {
            // 屏幕适配已禁用（如平板）：宽高、padding 等尺寸不做缩放，
            // 但运行期字体倍数仍需生效，只对文字大小做缩放。
            loadFontSizeOnly(view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            conversion.transform(viewGroup, this);
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                if (viewGroup.getChildAt(i) instanceof ViewGroup) {
                    loadView(viewGroup.getChildAt(i), conversion);
                } else {
                    conversion.transform(viewGroup.getChildAt(i), this);
                }
            }
        } else {
            conversion.transform(view, this);
        }
        
    }

    /**
     * 不做尺寸适配，只按运行期字体倍数缩放文字大小。
     * 不打已缩放标记，避免被误认为已经做过完整的屏幕适配。
     */
    private void loadFontSizeOnly(View view) {
        if (!isFontScaleEnabled() || view == null) {
            return;
        }
        // 已标记为“自行处理缩放”的 View（如编辑器在构造时手动设好字号的 EditText）不处理，
        // 与开启屏幕适配时 SimpleConversion 的行为保持一致。
        if (SimpleUtil.hasScaled(view)) {
            return;
        }
        if (view instanceof TextView) {
            loadFontSize(view);
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                loadFontSizeOnly(viewGroup.getChildAt(i));
            }
        }
    }

    /**
     * 运行期字体倍数是否生效（不等于 1 即生效）
     *
     * @return 是否生效
     */
    public boolean isFontScaleEnabled() {
        return Math.abs(fontScale - 1f) > 0.0001f;
    }
    
}
