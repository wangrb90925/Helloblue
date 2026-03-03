package com.cloudtenlabs.helloblue.custom;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;

import com.cloudtenlabs.helloblue.R;
import com.cloudtenlabs.helloblue.common.CommonUtils;

import java.util.ArrayList;
import java.util.List;

public class CustomPulsatorLayout extends RelativeLayout {

    public static final int INFINITE = 0;

    public static final int INTERP_LINEAR = 0;
    public static final int INTERP_ACCELERATE = 1;
    public static final int INTERP_DECELERATE = 2;
    public static final int INTERP_ACCELERATE_DECELERATE = 3;

    private static final int DEFAULT_COUNT = 4;
    private static final int DEFAULT_COLOR = Color.rgb(0, 116, 193);
    private static final int DEFAULT_DURATION = 7000;
    private static final int DEFAULT_REPEAT = INFINITE;
    private static final boolean DEFAULT_START_FROM_SCRATCH = true;
    private static final int DEFAULT_INTERPOLATOR = INTERP_LINEAR;

    private int mCount;
    private int mDuration;
    private int mRepeat;
    private boolean mStartFromScratch;
    private int mColor;
    private int mInterpolator;

    private final List<View> mViews = new ArrayList<>();
    private AnimatorSet mAnimatorSet;
    private Paint mPaint;
    private float mRadius;
    private float mCenterX;
    private float mCenterY;
    private boolean mIsStarted;

    /**
     * Simple constructor to use when creating a view from code.
     *
     * @param context The Context the view is running in, through which it can access the current
     *                theme, resources, etc.
     */
    public CustomPulsatorLayout(Context context) {
        this(context, null, 0);
    }

    /**
     * Constructor that is called when inflating a view from XML.
     *
     * @param context The Context the view is running in, through which it can access the current
     *                theme, resources, etc.
     * @param attrs The attributes of the XML tag that is inflating the view.
     */
    public CustomPulsatorLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    /**
     * Perform inflation from XML and apply a class-specific base style from a theme attribute.
     *
     * @param context The Context the view is running in, through which it can access the current
     *                theme, resources, etc.
     * @param attrs The attributes of the XML tag that is inflating the view.
     * @param defStyleAttr An attribute in the current theme that contains a reference to a style
     *                     resource that supplies default values for the view. Can be 0 to not look
     *                     for defaults.
     */
    public CustomPulsatorLayout(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        // get attributes
        TypedArray attr = context.getTheme().obtainStyledAttributes(
                attrs, R.styleable.Pulsator4Droid, 0, 0);

        mCount = DEFAULT_COUNT;
        mDuration = DEFAULT_DURATION;
        mRepeat = DEFAULT_REPEAT;
        mStartFromScratch = DEFAULT_START_FROM_SCRATCH;
        mColor = DEFAULT_COLOR;
        mInterpolator = DEFAULT_INTERPOLATOR;

        try {
            mCount = attr.getInteger(R.styleable.Pulsator4Droid_pulse_count, DEFAULT_COUNT);
            mDuration = attr.getInteger(R.styleable.Pulsator4Droid_pulse_duration,
                    DEFAULT_DURATION);
            mRepeat = attr.getInteger(R.styleable.Pulsator4Droid_pulse_repeat, DEFAULT_REPEAT);
            mStartFromScratch = attr.getBoolean(R.styleable.Pulsator4Droid_pulse_startFromScratch,
                    DEFAULT_START_FROM_SCRATCH);
            mColor = attr.getColor(R.styleable.Pulsator4Droid_pulse_color, DEFAULT_COLOR);
            mInterpolator = attr.getInteger(R.styleable.Pulsator4Droid_pulse_interpolator,
                    DEFAULT_INTERPOLATOR);
        } finally {
            attr.recycle();
        }

        // create paint
        mPaint = new Paint();
        mPaint.setAntiAlias(true);
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setColor(mColor);

        // create views
        build();
    }

    /**
     * Start pulse animation.
     */
    public synchronized void start() {
        if (null == mAnimatorSet || mIsStarted) {
            return;
        }

        mAnimatorSet.start();

        if (!mStartFromScratch) {
            ArrayList<Animator> animators = mAnimatorSet.getChildAnimations();
            for (Animator animator : animators) {
                ObjectAnimator objectAnimator = (ObjectAnimator) animator;

                long delay = objectAnimator.getStartDelay();
                objectAnimator.setStartDelay(0);
                objectAnimator.setCurrentPlayTime(mDuration - delay);
            }
        }
    }

    /**
     * Stop pulse animation.
     */
    public synchronized void stop() {
        if (null == mAnimatorSet || !mIsStarted) {
            return;
        }

        mAnimatorSet.end();
    }

    public synchronized boolean isStarted() {
        return (null != mAnimatorSet && mIsStarted);
    }

    /**
     * Get number of pulses.
     *
     * @return Number of pulses
     */
    public int getCount() {
        return mCount;
    }

    /**
     * Get pulse duration.
     *
     * @return Duration of single pulse in milliseconds
     */
    public int getDuration() {
        return mDuration;
    }

    /**
     * Set number of pulses.
     *
     * @param count Number of pulses
     */
    public void setCount(int count) {
        if (0 > count) {
            throw new IllegalArgumentException("Count cannot be negative");
        }

        if (count != mCount) {
            mCount = count;
            reset();
            invalidate();
        }
    }

    /**
     * Set single pulse duration.
     *
     * @param millis Pulse duration in milliseconds
     */
    public void setDuration(int millis) {
        if (0 > millis) {
            throw new IllegalArgumentException("Duration cannot be negative");
        }

        if (millis != mDuration) {
            mDuration = millis;
            reset();
            invalidate();
        }
    }

    /**
     * Gets the current color of the pulse effect in integer
     * Defaults to Color.rgb(0, 116, 193);
     * @return an integer representation of color
     */
    public int getColor() {
        return mColor;
    }

    /**
     * Sets the current color of the pulse effect in integer
     * Takes effect immediately
     * Usage: Color.parseColor("<hex-value>") or getResources().getColor(R.color.colorAccent)
     * @param color : an integer representation of color
     */
    public void setColor(int color) {
        if (color != mColor) {
            mColor = color;

            if (null != mPaint) {
                mPaint.setColor(color);
            }
        }
    }

    /**
     * Get current interpolator type used for animating.
     *
     * @return Interpolator type as int
     */
    public int getInterpolator() {
        return mInterpolator;
    }

    /**
     * Set current interpolator used for animating.
     *
     * @param type Interpolator type as int
     */
    public void setInterpolator(int type) {
        if (type != mInterpolator) {
            mInterpolator = type;
            reset();
            invalidate();
        }
    }

    @Override
    public void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec) - getPaddingLeft() - getPaddingRight();
        int height = MeasureSpec.getSize(heightMeasureSpec) - getPaddingTop() - getPaddingBottom();

        mCenterX = width * 0.5f;
        mCenterY = height * 0.5f;
        mRadius = Math.min(width, height) * 0.5f;

        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
    }

    /**
     * Remove all views and animators.
     */
    private void clear() {
        // remove animators
        stop();

        // remove old views
        for (View view : mViews) {
            removeView(view);
        }
        mViews.clear();
    }

    /**
     * Build pulse views and animators.
     */
    private void build() {
        // create views and animators
        LayoutParams layoutParams = new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);

        int repeatCount = (INFINITE == mRepeat) ? ValueAnimator.INFINITE : mRepeat;

        List<Animator> animators = new ArrayList<>();
        if (2 == mCount) {
            for (int index = 0; index < mCount; index++) {
                // setup view
                PulseView pulseView = new PulseView(getContext(), index,true);
                pulseView.setScaleX(1);
                pulseView.setScaleY(1);
                if (0 == index) {
                    pulseView.setAlpha(0.15f);
                } else {
                    pulseView.setAlpha(1);
                }

                if (1 == index) {
                    LayoutParams layoutParams1 = new LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT);
                    layoutParams1.bottomMargin = CommonUtils.INSTANCE.dpToPx(10);
                    layoutParams1.topMargin = CommonUtils.INSTANCE.dpToPx(10);
                    layoutParams1.leftMargin = CommonUtils.INSTANCE.dpToPx(10);
                    layoutParams1.rightMargin = CommonUtils.INSTANCE.dpToPx(10);
                    addView(pulseView, 1, layoutParams1);
                } else {
                    addView(pulseView, index, layoutParams);
                }
                mViews.add(pulseView);

                long delay = (long) index * mDuration / mCount;

                // setup animators
                ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(pulseView, "ScaleX", 1.0f, 1.2f);
                scaleXAnimator.setRepeatCount(-1);
                scaleXAnimator.setRepeatMode(ValueAnimator.REVERSE);
                //scaleXAnimator.setStartDelay(delay);
                animators.add(scaleXAnimator);

                ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(pulseView, "ScaleY", 1.0f, 1.2f);
                scaleYAnimator.setRepeatCount(-1);
                scaleYAnimator.setRepeatMode(ValueAnimator.REVERSE);
                //scaleYAnimator.setStartDelay(delay);
                animators.add(scaleYAnimator);

//            ObjectAnimator alphaAnimator = ObjectAnimator.ofFloat(pulseView, "Alpha", 1f, 0f);
//            alphaAnimator.setRepeatCount(0);
//            alphaAnimator.setRepeatMode(ObjectAnimator.RESTART);
//            alphaAnimator.setStartDelay(delay);
//            animators.add(alphaAnimator);
            }
        }else if (4 == mCount){
            for (int index = 0; index < mCount; index++) {
                // setup view
                PulseView pulseView = new PulseView(getContext(), index,false);
                pulseView.setScaleX(1);
                pulseView.setScaleY(1);
                float to = 1.0f;
                if (0 == index) {
                    pulseView.setAlpha(0.1f);
                    to = 3.25f;
                }
                else if (1 == index) {
                    pulseView.setAlpha(0.15f);
                    to = 2.5f;
                }
                else if (2 == index) {
                    pulseView.setAlpha(0.2f);
                    to = 1.75f;
                }else {
                    pulseView.setAlpha(1);
                    to = 1.25f;
                }

                addView(pulseView, index, layoutParams);
                mViews.add(pulseView);

                // setup animators
                ObjectAnimator scaleXAnimator = ObjectAnimator.ofFloat(pulseView, "ScaleX", 1.0f, to);
                scaleXAnimator.setRepeatCount(-1);
                scaleXAnimator.setRepeatMode(ValueAnimator.REVERSE);
                //scaleXAnimator.setStartDelay(delay);
                animators.add(scaleXAnimator);

                ObjectAnimator scaleYAnimator = ObjectAnimator.ofFloat(pulseView, "ScaleY", 1.0f, to);
                scaleYAnimator.setRepeatCount(-1);
                scaleYAnimator.setRepeatMode(ValueAnimator.REVERSE);
                //scaleYAnimator.setStartDelay(delay);
                animators.add(scaleYAnimator);
            }
        }

        mAnimatorSet = new AnimatorSet();
        mAnimatorSet.playTogether(animators);
        mAnimatorSet.setInterpolator(createInterpolator(mInterpolator));
        mAnimatorSet.setDuration(mDuration);
        mAnimatorSet.addListener(mAnimatorListener);
    }

    /**
     * Reset views and animations.
     */
    private void reset() {
        boolean isStarted = isStarted();

        clear();
        build();

        if (isStarted) {
            start();
        }
    }

    /**
     * Create interpolator from type.
     *
     * @param type Interpolator type as int
     * @return Interpolator object of type
     */
    private static Interpolator createInterpolator(int type) {
        switch (type) {
            case INTERP_ACCELERATE:
                return new AccelerateInterpolator();
            case INTERP_DECELERATE:
                return new DecelerateInterpolator();
            case INTERP_ACCELERATE_DECELERATE:
                return new AccelerateDecelerateInterpolator();
            default:
                return new LinearInterpolator();
        }
    }

    private class PulseView extends View {

        private final int idx;
        private final boolean margin;
        public PulseView(Context context,int index,boolean mgn) {
            super(context);
            idx = index;
            margin = mgn;
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            if (margin) {
                if (0 == idx) canvas.drawCircle(mCenterX, mCenterY, mRadius, mPaint);
                else
                    canvas.drawCircle(mCenterX - CommonUtils.INSTANCE.dpToPx(10), mCenterY - CommonUtils.INSTANCE.dpToPx(10), mRadius - CommonUtils.INSTANCE.dpToPx(10), mPaint);
            }else{
                canvas.drawCircle(mCenterX, mCenterY, mRadius, mPaint);
            }
        }

    }

    private final Animator.AnimatorListener mAnimatorListener = new Animator.AnimatorListener() {

        @Override
        public void onAnimationStart(@NonNull Animator animator) {
            mIsStarted = true;
        }

        @Override
        public void onAnimationEnd(@NonNull Animator animator) {
            mIsStarted = false;
        }

        @Override
        public void onAnimationCancel(@NonNull Animator animator) {
            mIsStarted = false;
        }

        @Override
        public void onAnimationRepeat(@NonNull Animator animator) {
        }

    };

}
