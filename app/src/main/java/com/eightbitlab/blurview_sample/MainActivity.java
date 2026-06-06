package com.eightbitlab.blurview_sample;

import android.graphics.Outline;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.SeekBar;

import androidx.activity.ComponentDialog;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;

import eightbitlab.com.blurview.BlurTarget;
import eightbitlab.com.blurview.BlurView;

public class MainActivity extends AppCompatActivity {

    private static final float DEFAULT_BLUR_RADIUS = 25f;
    private static final float MIN_BLUR_RADIUS = 4f;
    private static final float BLUR_RADIUS_STEP = 4f;

    private ViewPager viewPager;
    private BlurTarget target;
    private TabLayout tabLayout;
    private BlurView bottomBlurView;
    private BlurView topBlurView;
    private SeekBar radiusSeekBar;
    private Button showDialogButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initView();
        setupBlurView();
        setupViewPager();
        setupDialogButton();
        EdgeToEdge.enable(this);

        ViewCompat.setOnApplyWindowInsetsListener(bottomBlurView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            bottomBlurView.setPadding(0, 0, 0, insets.bottom);
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) topBlurView.getLayoutParams();
            params.topMargin = (int) (insets.top * 1.5);
            topBlurView.setLayoutParams(params);

            return windowInsets;
        });
    }

    private void initView() {
        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);
        bottomBlurView = findViewById(R.id.bottomBlurView);
        topBlurView = findViewById(R.id.topBlurView);
        target = findViewById(R.id.target);
        showDialogButton = findViewById(R.id.showDialogButton);
        // Rounded corners + casting elevation shadow with transparent background
        topBlurView.setClipToOutline(true);
        topBlurView.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                topBlurView.getBackground().getOutline(outline);
                outline.setAlpha(1f);
            }
        });
        radiusSeekBar = findViewById(R.id.radiusSeekBar);
    }

    private void setupViewPager() {
        viewPager.setOffscreenPageLimit(2);
        viewPager.setAdapter(new ViewPagerAdapter(getSupportFragmentManager()));
        tabLayout.setupWithViewPager(viewPager);
    }

    private void setupBlurView() {
        //set background, if your root layout doesn't have one
        final Drawable windowBackground = getWindow().getDecorView().getBackground();
        topBlurView.setupWith(target)
                .setFrameClearDrawable(windowBackground)
                .setBlurRadius(DEFAULT_BLUR_RADIUS);

        bottomBlurView.setupWith(target)
                .setFrameClearDrawable(windowBackground)
                .setBlurRadius(DEFAULT_BLUR_RADIUS);

        int initialProgress = (int) (DEFAULT_BLUR_RADIUS * BLUR_RADIUS_STEP);
        radiusSeekBar.setProgress(initialProgress);

        radiusSeekBar.setOnSeekBarChangeListener(new SeekBarListenerAdapter() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                float blurRadius = getCurrentBlurRadius();
                topBlurView.setBlurRadius(blurRadius);
                bottomBlurView.setBlurRadius(blurRadius);
            }
        });
    }

    private void setupDialogButton() {
        showDialogButton.setOnClickListener(v -> showFullscreenBlurDialog());
    }

    private void showFullscreenBlurDialog() {
        var dialog = new ComponentDialog(this, R.style.FullScreenDialog);
        dialog.setContentView(R.layout.dialog_fullscreen_blur);

        BlurView dialogBlurView = dialog.findViewById(R.id.dialogBlurView);
        dialogBlurView.setupWith(target)
                .setFrameClearDrawable(getWindow().getDecorView().getBackground())
                .setBlurRadius(getCurrentBlurRadius());

        Button closeDialogButton = dialog.findViewById(R.id.closeDialogButton);
        closeDialogButton.setOnClickListener(v -> dialog.dismiss());

        Window window = dialog.getWindow();
        if (window != null) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }
        dialog.show();
        window = dialog.getWindow();
        if (window != null) {
            WindowCompat.enableEdgeToEdge(window);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }


    private float getCurrentBlurRadius() {
        float blurRadius = radiusSeekBar.getProgress() / BLUR_RADIUS_STEP;
        return Math.max(blurRadius, MIN_BLUR_RADIUS);
    }

    static class ViewPagerAdapter extends FragmentPagerAdapter {

        ViewPagerAdapter(FragmentManager fragmentManager) {
            super(fragmentManager);
        }

        @Override
        public Fragment getItem(int position) {
            return Page.values()[position].getFragment();
        }

        @Override
        public CharSequence getPageTitle(int position) {
            return Page.values()[position].getTitle();
        }

        @Override
        public int getCount() {
            return Page.values().length;
        }
    }

    enum Page {
        FIRST("ScrollView") {
            @Override
            Fragment getFragment() {
                return new ScrollFragment();
            }
        },
        SECOND("RecyclerView") {
            @Override
            Fragment getFragment() {
                return new ListFragment();
            }
        },
        THIRD("Static") {
            @Override
            Fragment getFragment() {
                return new ImageFragment();
            }
        };

        private String title;

        Page(String title) {
            this.title = title;
        }

        String getTitle() {
            return title;
        }

        abstract Fragment getFragment();
    }
}
