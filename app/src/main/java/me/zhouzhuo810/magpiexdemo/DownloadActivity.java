package me.zhouzhuo810.magpiexdemo;

import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.hjq.permissions.OnPermissionCallback;
import com.hjq.permissions.XXPermissions;
import com.hjq.permissions.permission.PermissionLists;
import com.hjq.permissions.permission.base.IPermission;

import java.io.File;
import java.io.InputStream;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.schedulers.Schedulers;
import me.jessyan.progressmanager.ProgressListener;
import me.jessyan.progressmanager.ProgressManager;
import me.jessyan.progressmanager.body.ProgressInfo;
import me.zhouzhuo810.magpiex.ui.act.BaseActivity;
import me.zhouzhuo810.magpiex.ui.widget.MarkView;
import me.zhouzhuo810.magpiex.ui.widget.TitleBar;
import me.zhouzhuo810.magpiex.utils.FileUtil;
import me.zhouzhuo810.magpiex.utils.ToastUtil;
import me.zhouzhuo810.magpiexdemo.api.Api;
import okhttp3.ResponseBody;

/**
 * Retrofit下载监听测试，与Magpie框架无关
 */
public class DownloadActivity extends BaseActivity {
    
    private ProgressBar pb;
    private ImageView ivPic;
    
    @Override
    public boolean shouldSupportMultiLanguage() {
        return true;
    }
    
    public void downloadStart(View v) {
        XXPermissions.with(this)
            .permission(PermissionLists.getManageExternalStoragePermission())
            .request(new OnPermissionCallback() {
                @Override
                public void onResult(@NonNull List<IPermission> grantedList, @NonNull List<IPermission> deniedList) {
                    boolean allGranted = deniedList.isEmpty();
                    if (allGranted) {
                        startDownload();
                    } else {
                        // 判断请求失败的权限是否被用户勾选了不再询问的选项
                        boolean doNotAskAgain = XXPermissions.isDoNotAskAgainPermissions(DownloadActivity.this, deniedList);
                        if (doNotAskAgain) {
                            // 这里弹窗说明，并进入设置。
                        }
                    }
                }
            });
    }
    
    private void startDownload() {
        //设置下载进度监听
        ProgressManager.getInstance().addResponseListener(Api.DOWNLOAD_URL, new ProgressListener() {
            @Override
            public void onProgress(ProgressInfo progressInfo) {
                int percent = progressInfo.getPercent();
                pb.setProgress(percent);
            }
            
            @Override
            public void onError(long id, Exception e) {
                ToastUtil.showShortToast(e.getMessage());
            }
        });
        final String testFilePath = Environment.getExternalStorageDirectory().getAbsolutePath() + File.separator + "test.jpg";
        Api.getApi().downloadUrl(Api.DOWNLOAD_URL)
            .subscribeOn(Schedulers.io())
            .observeOn(Schedulers.io())
            .doOnNext(new Consumer<ResponseBody>() {
                @Override
                public void accept(ResponseBody responseBody) {
                    InputStream inputStream = responseBody.byteStream();
                    FileUtil.saveFile(inputStream, testFilePath);
                }
            })
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(new Observer<ResponseBody>() {
                @Override
                public void onSubscribe(Disposable d) {
                }
                
                @Override
                public void onNext(ResponseBody responseBody) {
                    Glide.with(DownloadActivity.this)
                        .applyDefaultRequestOptions(new RequestOptions()
                            .diskCacheStrategy(DiskCacheStrategy.NONE)
                            .skipMemoryCache(true))
                        .load(testFilePath).into(ivPic);
                }
                
                @Override
                public void onError(Throwable e) {
                    ToastUtil.showShortToast(e.getMessage());
                }
                
                @Override
                public void onComplete() {
                
                }
            });
    }
    
    @Override
    public int getLayoutId() {
        return R.layout.activity_download;
    }
    
    @Override
    public void initView(@Nullable Bundle savedInstanceState) {
        TitleBar titleBar = findViewById(R.id.title_bar);
        titleBar.setOnTitleClickListener(new TitleBar.OnTitleClick() {
            @Override
            public void onLeftClick(ImageView ivLeft, MarkView mv, TextView tvLeft) {
                closeAct();
            }
            
            @Override
            public void onTitleClick(TextView tvTitle) {
            
            }
            
            @Override
            public void onRightClick(ImageView ivRight, MarkView mv, TextView tvRight) {
            
            }
        });
        pb = findViewById(R.id.pb);
        ivPic = findViewById(R.id.iv_pic);
        
    }
    
    @Override
    public void initData() {
    
    }
    
    @Override
    public void initEvent() {
    
    }
}
