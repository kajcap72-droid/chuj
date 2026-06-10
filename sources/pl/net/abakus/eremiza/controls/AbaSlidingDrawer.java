package pl.net.abakus.eremiza.controls;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.constraintlayout.core.widgets.analyzer.BasicMeasure;
import pl.net.abakus.eremiza.R;

/* JADX INFO: loaded from: classes2.dex */
public class AbaSlidingDrawer extends ViewGroup {
    private static final int ANIMATION_FRAME_DURATION = 16;
    private static final int COLLAPSED_FULL_CLOSED = -10002;
    private static final int EXPANDED_FULL_OPEN = -10001;
    private static final float MAXIMUM_ACCELERATION = 2000.0f;
    private static final float MAXIMUM_MAJOR_VELOCITY = 200.0f;
    private static final float MAXIMUM_MINOR_VELOCITY = 150.0f;
    private static final float MAXIMUM_TAP_VELOCITY = 100.0f;
    private static final int MSG_ANIMATE = 1000;
    private static final int TAP_THRESHOLD = 6;
    private static final int VELOCITY_UNITS = 1000;
    private boolean mAllowSingleTap;
    private boolean mAnimateOnClick;
    private float mAnimatedAcceleration;
    private float mAnimatedVelocity;
    private boolean mAnimating;
    private long mAnimationLastTime;
    private float mAnimationPosition;
    private int mBottomOffset;
    private View mContent;
    private final int mContentId;
    private long mCurrentAnimationTime;
    private boolean mExpanded;
    private final Rect mFrame;
    private View mHandle;
    private int mHandleHeight;
    private final int mHandleId;
    private int mHandlePad;
    private Side mHandlePos;
    private int mHandleWidth;
    private final Handler mHandler;
    private final Rect mInvalidate;
    private boolean mInvert;
    private boolean mLocked;
    private final int mMaximumAcceleration;
    private final int mMaximumMajorVelocity;
    private final int mMaximumMinorVelocity;
    private final int mMaximumTapVelocity;
    private OnDrawerCloseListener mOnDrawerCloseListener;
    private OnDrawerOpenListener mOnDrawerOpenListener;
    private OnDrawerScrollListener mOnDrawerScrollListener;
    private Orientation mOrientation;
    private final int mTapThreshold;
    private int mTopOffset;
    private int mTouchDelta;
    private boolean mTracking;
    private VelocityTracker mVelocityTracker;
    private final int mVelocityUnits;
    private boolean mVertical;

    public interface OnDrawerCloseListener {
        void onDrawerClosed();
    }

    public interface OnDrawerOpenListener {
        void onDrawerOpened();
    }

    public interface OnDrawerScrollListener {
        void onScrollEnded();

        void onScrollStarted();
    }

    public AbaSlidingDrawer(Context context, View view, View view2, Orientation orientation) {
        super(context);
        this.mFrame = new Rect();
        this.mInvalidate = new Rect();
        this.mHandler = new SlidingHandler();
        this.mAllowSingleTap = true;
        this.mAnimateOnClick = true;
        if (view == null) {
            throw new NullPointerException("Handle cannot be null.");
        }
        this.mHandle = view;
        addView(view);
        this.mHandle.setOnClickListener(new DrawerToggler());
        if (view2 == null) {
            throw new IllegalArgumentException("Content cannot be null.");
        }
        this.mContent = view2;
        addView(view2);
        this.mContent.setVisibility(8);
        this.mContentId = 0;
        this.mHandleId = 0;
        setOrientation(orientation);
        float f = getResources().getDisplayMetrics().density;
        this.mTapThreshold = (int) ((6.0f * f) + 0.5f);
        this.mMaximumTapVelocity = (int) ((MAXIMUM_TAP_VELOCITY * f) + 0.5f);
        this.mMaximumMinorVelocity = (int) ((MAXIMUM_MINOR_VELOCITY * f) + 0.5f);
        this.mMaximumMajorVelocity = (int) ((200.0f * f) + 0.5f);
        this.mMaximumAcceleration = (int) ((MAXIMUM_ACCELERATION * f) + 0.5f);
        this.mVelocityUnits = (int) ((f * 1000.0f) + 0.5f);
    }

    public AbaSlidingDrawer(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public AbaSlidingDrawer(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mFrame = new Rect();
        this.mInvalidate = new Rect();
        this.mHandler = new SlidingHandler();
        this.mAllowSingleTap = true;
        this.mAnimateOnClick = true;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.AbaSlidingDrawer, i, 0);
        int integer = typedArrayObtainStyledAttributes.getInteger(5, Orientation.TOP.value);
        setOrientation(Orientation.getByValue(integer));
        this.mHandlePos = Side.getByValue(integer);
        this.mBottomOffset = (int) typedArrayObtainStyledAttributes.getDimension(2, 0.0f);
        this.mTopOffset = (int) typedArrayObtainStyledAttributes.getDimension(6, 0.0f);
        this.mAllowSingleTap = typedArrayObtainStyledAttributes.getBoolean(0, true);
        this.mAnimateOnClick = typedArrayObtainStyledAttributes.getBoolean(1, true);
        int resourceId = typedArrayObtainStyledAttributes.getResourceId(4, 0);
        if (resourceId == 0) {
            throw new IllegalArgumentException("The handle attribute is required and must refer to a valid child.");
        }
        int resourceId2 = typedArrayObtainStyledAttributes.getResourceId(3, 0);
        if (resourceId2 == 0) {
            throw new IllegalArgumentException("The content attribute is required and must refer to a valid child.");
        }
        if (resourceId == resourceId2) {
            throw new IllegalArgumentException("The content and handle attributes must refer to different children.");
        }
        this.mHandleId = resourceId;
        this.mContentId = resourceId2;
        float f = getResources().getDisplayMetrics().density;
        this.mTapThreshold = (int) ((6.0f * f) + 0.5f);
        this.mMaximumTapVelocity = (int) ((MAXIMUM_TAP_VELOCITY * f) + 0.5f);
        this.mMaximumMinorVelocity = (int) ((MAXIMUM_MINOR_VELOCITY * f) + 0.5f);
        this.mMaximumMajorVelocity = (int) ((200.0f * f) + 0.5f);
        this.mMaximumAcceleration = (int) ((MAXIMUM_ACCELERATION * f) + 0.5f);
        this.mVelocityUnits = (int) ((f * 1000.0f) + 0.5f);
        typedArrayObtainStyledAttributes.recycle();
        setAlwaysDrawnWithCacheEnabled(false);
    }

    public Orientation getOrientation() {
        return this.mOrientation;
    }

    public void setOrientation(Orientation orientation) {
        this.mOrientation = orientation;
        this.mVertical = orientation == Orientation.BOTTOM || this.mOrientation == Orientation.TOP;
        this.mInvert = this.mOrientation == Orientation.LEFT || this.mOrientation == Orientation.TOP;
        requestLayout();
        invalidate();
    }

    public Side getHandlePosition() {
        return this.mHandlePos;
    }

    public void setHandlePosition(Side side) {
        this.mHandlePos = side;
        requestLayout();
        invalidate();
    }

    public void setHandlePadding(int i) {
        this.mHandlePad = i;
        requestLayout();
        invalidate();
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        int i = this.mHandleId;
        if (i > 0) {
            View viewFindViewById = findViewById(i);
            this.mHandle = viewFindViewById;
            if (viewFindViewById == null) {
                throw new IllegalArgumentException("The handle attribute is must refer to an existing child.");
            }
            viewFindViewById.setOnClickListener(new DrawerToggler());
        }
        int i2 = this.mContentId;
        if (i2 > 0) {
            View viewFindViewById2 = findViewById(i2);
            this.mContent = viewFindViewById2;
            if (viewFindViewById2 == null) {
                throw new IllegalArgumentException("The content attribute is must refer to an existing child.");
            }
            viewFindViewById2.setVisibility(8);
        }
        super.onFinishInflate();
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int mode = View.MeasureSpec.getMode(i);
        int size = View.MeasureSpec.getSize(i);
        int mode2 = View.MeasureSpec.getMode(i2);
        int size2 = View.MeasureSpec.getSize(i2);
        if (mode == 0 || mode2 == 0) {
            throw new RuntimeException("SlidingDrawer cannot have UNSPECIFIED dimensions");
        }
        View view = this.mHandle;
        measureChild(view, i, i2);
        if (this.mVertical) {
            this.mContent.measure(View.MeasureSpec.makeMeasureSpec(size, BasicMeasure.EXACTLY), View.MeasureSpec.makeMeasureSpec((size2 - view.getMeasuredHeight()) - this.mTopOffset, BasicMeasure.EXACTLY));
        } else {
            this.mContent.measure(View.MeasureSpec.makeMeasureSpec((size - view.getMeasuredWidth()) - this.mTopOffset, BasicMeasure.EXACTLY), View.MeasureSpec.makeMeasureSpec(size2, BasicMeasure.EXACTLY));
        }
        setMeasuredDimension(size, size2);
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        long drawingTime = getDrawingTime();
        View view = this.mHandle;
        Orientation orientation = this.mOrientation;
        drawChild(canvas, view, drawingTime);
        if (this.mTracking || this.mAnimating) {
            Bitmap drawingCache = this.mContent.getDrawingCache();
            if (drawingCache != null) {
                int iOrdinal = orientation.ordinal();
                if (iOrdinal == 0) {
                    canvas.drawBitmap(drawingCache, 0.0f, view.getTop() - drawingCache.getHeight(), (Paint) null);
                    return;
                }
                if (iOrdinal == 1) {
                    canvas.drawBitmap(drawingCache, view.getLeft() - drawingCache.getWidth(), 0.0f, (Paint) null);
                    return;
                } else if (iOrdinal == 2) {
                    canvas.drawBitmap(drawingCache, 0.0f, view.getBottom(), (Paint) null);
                    return;
                } else {
                    if (iOrdinal != 3) {
                        return;
                    }
                    canvas.drawBitmap(drawingCache, view.getRight(), 0.0f, (Paint) null);
                    return;
                }
            }
            canvas.save();
            int iOrdinal2 = orientation.ordinal();
            if (iOrdinal2 == 0) {
                canvas.translate(0.0f, view.getTop() - this.mContent.getHeight());
            } else if (iOrdinal2 == 1) {
                canvas.translate(view.getLeft() - this.mContent.getWidth(), 0.0f);
            } else if (iOrdinal2 == 2) {
                canvas.translate(0.0f, view.getTop() - this.mTopOffset);
            } else if (iOrdinal2 == 3) {
                canvas.translate(view.getLeft() - this.mTopOffset, 0.0f);
            }
            drawChild(canvas, this.mContent, drawingTime);
            canvas.restore();
            return;
        }
        if (this.mExpanded) {
            drawChild(canvas, this.mContent, drawingTime);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        int i5;
        int i6;
        int i7;
        if (this.mTracking) {
            return;
        }
        int i8 = i3 - i;
        int i9 = i4 - i2;
        View view = this.mHandle;
        int measuredWidth = view.getMeasuredWidth();
        int measuredHeight = view.getMeasuredHeight();
        View view2 = this.mContent;
        int iOrdinal = this.mOrientation.ordinal();
        int i10 = 0;
        if (iOrdinal == 0) {
            int iOrdinal2 = this.mHandlePos.ordinal();
            if (iOrdinal2 == 1) {
                i5 = this.mHandlePad;
            } else if (iOrdinal2 == 3) {
                i5 = (i8 - measuredWidth) - this.mHandlePad;
            } else {
                i5 = (i8 - measuredWidth) / 2;
            }
            int i11 = this.mExpanded ? (i9 - measuredHeight) - this.mTopOffset : -this.mBottomOffset;
            int i12 = i9 - measuredHeight;
            view2.layout(0, (i12 - this.mTopOffset) - view2.getMeasuredHeight(), view2.getMeasuredWidth(), i12 - this.mTopOffset);
            i10 = i5;
            i6 = i11;
        } else if (iOrdinal != 1) {
            if (iOrdinal == 2) {
                int iOrdinal3 = this.mHandlePos.ordinal();
                if (iOrdinal3 == 1) {
                    i7 = this.mHandlePad;
                } else if (iOrdinal3 == 3) {
                    i7 = (i8 - measuredWidth) - this.mHandlePad;
                } else {
                    i7 = (i8 - measuredWidth) / 2;
                }
                i6 = this.mExpanded ? this.mTopOffset : (i9 - measuredHeight) + this.mBottomOffset;
                view2.layout(0, this.mTopOffset + measuredHeight, view2.getMeasuredWidth(), this.mTopOffset + measuredHeight + view2.getMeasuredHeight());
            } else if (iOrdinal != 3) {
                i6 = 0;
            } else {
                i7 = this.mExpanded ? this.mTopOffset : (i8 - measuredWidth) + this.mBottomOffset;
                int iOrdinal4 = this.mHandlePos.ordinal();
                if (iOrdinal4 == 0) {
                    i6 = this.mHandlePad;
                } else if (iOrdinal4 == 2) {
                    i6 = (i9 - measuredHeight) - this.mHandlePad;
                } else {
                    i6 = (i9 - measuredHeight) / 2;
                }
                int i13 = this.mTopOffset;
                view2.layout(i13 + measuredWidth, 0, i13 + measuredWidth + view2.getMeasuredWidth(), view2.getMeasuredHeight());
            }
            i10 = i7;
        } else {
            int i14 = this.mExpanded ? (i8 - measuredWidth) - this.mTopOffset : -this.mBottomOffset;
            int iOrdinal5 = this.mHandlePos.ordinal();
            if (iOrdinal5 == 0) {
                i6 = this.mHandlePad;
            } else if (iOrdinal5 == 2) {
                i6 = (i9 - measuredHeight) - this.mHandlePad;
            } else {
                i6 = (i9 - measuredHeight) / 2;
            }
            int i15 = i8 - measuredWidth;
            view2.layout((i15 - this.mTopOffset) - view2.getMeasuredWidth(), 0, i15 - this.mTopOffset, view2.getMeasuredHeight());
            i10 = i14;
        }
        view.layout(i10, i6, measuredWidth + i10, measuredHeight + i6);
        this.mHandleHeight = view.getHeight();
        this.mHandleWidth = view.getWidth();
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        if (this.mLocked) {
            return false;
        }
        int action = motionEvent.getAction();
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        Rect rect = this.mFrame;
        View view = this.mHandle;
        view.getHitRect(rect);
        if (!this.mTracking && !rect.contains((int) x, (int) y)) {
            return false;
        }
        if (action == 0) {
            this.mTracking = true;
            view.setPressed(true);
            prepareContent();
            OnDrawerScrollListener onDrawerScrollListener = this.mOnDrawerScrollListener;
            if (onDrawerScrollListener != null) {
                onDrawerScrollListener.onScrollStarted();
            }
            int side = getSide();
            this.mTouchDelta = (int) (y - side);
            prepareTracking(side);
            this.mVelocityTracker.addMovement(motionEvent);
        }
        return true;
    }

    private int getSide() {
        return this.mVertical ? this.mHandle.getTop() : this.mHandle.getLeft();
    }

    /* JADX WARN: Removed duplicated region for block: B:19:0x0034  */
    @Override // android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean onTouchEvent(android.view.MotionEvent r12) {
        /*
            Method dump skipped, instruction units count: 219
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.controls.AbaSlidingDrawer.onTouchEvent(android.view.MotionEvent):boolean");
    }

    private boolean inThreshold(int i, int i2) {
        int iOrdinal = this.mOrientation.ordinal();
        if (iOrdinal == 0) {
            boolean z = this.mExpanded;
            return (!z && i < this.mTapThreshold - this.mBottomOffset) || (z && i > (((getBottom() - getTop()) - this.mHandleHeight) - this.mTopOffset) - this.mTapThreshold);
        }
        if (iOrdinal == 1) {
            boolean z2 = this.mExpanded;
            return (!z2 && i2 < this.mTapThreshold - this.mBottomOffset) || (z2 && i2 > (((getRight() - getLeft()) - this.mHandleWidth) - this.mTopOffset) - this.mTapThreshold);
        }
        if (iOrdinal == 2) {
            boolean z3 = this.mExpanded;
            return (z3 && i < this.mTapThreshold + this.mTopOffset) || (!z3 && i > (((this.mBottomOffset + getBottom()) - getTop()) - this.mHandleHeight) - this.mTapThreshold);
        }
        if (iOrdinal != 3) {
            return false;
        }
        boolean z4 = this.mExpanded;
        return (z4 && i2 < this.mTapThreshold + this.mTopOffset) || (!z4 && i2 > (((this.mBottomOffset + getRight()) - getLeft()) - this.mHandleWidth) - this.mTapThreshold);
    }

    private void animateClose(int i) {
        prepareTracking(i);
        performFling(i, this.mMaximumAcceleration * (this.mInvert ? -1 : 1), true);
    }

    private void animateOpen(int i) {
        prepareTracking(i);
        performFling(i, this.mMaximumAcceleration * (this.mInvert ? 1 : -1), true);
    }

    /* JADX WARN: Removed duplicated region for block: B:21:0x003f  */
    /* JADX WARN: Removed duplicated region for block: B:39:0x0078  */
    /* JADX WARN: Removed duplicated region for block: B:56:0x00b2  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void performFling(int r4, float r5, boolean r6) {
        /*
            Method dump skipped, instruction units count: 225
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: pl.net.abakus.eremiza.controls.AbaSlidingDrawer.performFling(int, float, boolean):void");
    }

    private void prepareTracking(int i) {
        this.mTracking = true;
        this.mVelocityTracker = VelocityTracker.obtain();
        if (!this.mExpanded) {
            this.mAnimatedAcceleration = this.mMaximumAcceleration;
            this.mAnimatedVelocity = this.mMaximumMajorVelocity;
            int iOrdinal = this.mOrientation.ordinal();
            if (iOrdinal == 0 || iOrdinal == 1) {
                this.mAnimationPosition = this.mBottomOffset;
            } else if (iOrdinal == 2) {
                this.mAnimationPosition = (this.mBottomOffset + getHeight()) - this.mHandleHeight;
            } else if (iOrdinal == 3) {
                this.mAnimationPosition = (this.mBottomOffset + getWidth()) - this.mHandleWidth;
            }
            moveHandle((int) this.mAnimationPosition);
            this.mAnimating = true;
            this.mHandler.removeMessages(1000);
            long jUptimeMillis = SystemClock.uptimeMillis();
            this.mAnimationLastTime = jUptimeMillis;
            this.mCurrentAnimationTime = jUptimeMillis + 16;
            this.mAnimating = true;
            return;
        }
        if (this.mAnimating) {
            this.mAnimating = false;
            this.mHandler.removeMessages(1000);
        }
        moveHandle(i);
    }

    private void moveHandle(int i) {
        int bottom;
        int right;
        View view = this.mHandle;
        int iOrdinal = this.mOrientation.ordinal();
        if (iOrdinal == 0) {
            if (i == EXPANDED_FULL_OPEN) {
                view.offsetTopAndBottom((((getBottom() - getTop()) - this.mTopOffset) - this.mHandleHeight) - view.getTop());
                invalidate();
                return;
            }
            if (i == COLLAPSED_FULL_CLOSED) {
                view.offsetTopAndBottom((-this.mBottomOffset) - view.getTop());
                invalidate();
                return;
            }
            int top = view.getTop();
            int i2 = i - top;
            int i3 = this.mBottomOffset;
            if (i >= (-i3)) {
                if (i > ((getBottom() - getTop()) - this.mTopOffset) - this.mHandleHeight) {
                    bottom = ((getBottom() - getTop()) - this.mTopOffset) - this.mHandleHeight;
                }
                view.offsetTopAndBottom(i2);
                Rect rect = this.mFrame;
                Rect rect2 = this.mInvalidate;
                view.getHitRect(rect);
                rect2.set(rect);
                rect2.union(rect.left, rect.top - i2, rect.right, rect.bottom - i2);
                rect2.union(0, rect.bottom - i2, getWidth(), (rect.bottom - i2) + this.mContent.getHeight());
                invalidate();
                return;
            }
            bottom = -i3;
            i2 = bottom - top;
            view.offsetTopAndBottom(i2);
            Rect rect3 = this.mFrame;
            Rect rect22 = this.mInvalidate;
            view.getHitRect(rect3);
            rect22.set(rect3);
            rect22.union(rect3.left, rect3.top - i2, rect3.right, rect3.bottom - i2);
            rect22.union(0, rect3.bottom - i2, getWidth(), (rect3.bottom - i2) + this.mContent.getHeight());
            invalidate();
            return;
        }
        if (iOrdinal == 1) {
            if (i == EXPANDED_FULL_OPEN) {
                view.offsetLeftAndRight((((getRight() - getLeft()) - this.mTopOffset) - this.mHandleWidth) - view.getLeft());
                invalidate();
                return;
            }
            if (i == COLLAPSED_FULL_CLOSED) {
                view.offsetLeftAndRight((-this.mBottomOffset) - view.getLeft());
                invalidate();
                return;
            }
            int left = view.getLeft();
            int i4 = i - left;
            int i5 = this.mBottomOffset;
            if (i >= (-i5)) {
                if (i > ((getRight() - getLeft()) - this.mTopOffset) - this.mHandleWidth) {
                    right = ((getRight() - getLeft()) - this.mTopOffset) - this.mHandleWidth;
                }
                view.offsetLeftAndRight(i4);
                Rect rect4 = this.mFrame;
                Rect rect5 = this.mInvalidate;
                view.getHitRect(rect4);
                rect5.set(rect4);
                rect5.union(rect4.left - i4, rect4.top, rect4.right - i4, rect4.bottom);
                rect5.union(rect4.right - i4, 0, (rect4.right - i4) + this.mContent.getWidth(), getHeight());
                invalidate(rect5);
                return;
            }
            right = -i5;
            i4 = right - left;
            view.offsetLeftAndRight(i4);
            Rect rect42 = this.mFrame;
            Rect rect52 = this.mInvalidate;
            view.getHitRect(rect42);
            rect52.set(rect42);
            rect52.union(rect42.left - i4, rect42.top, rect42.right - i4, rect42.bottom);
            rect52.union(rect42.right - i4, 0, (rect42.right - i4) + this.mContent.getWidth(), getHeight());
            invalidate(rect52);
            return;
        }
        if (iOrdinal == 2) {
            if (i == EXPANDED_FULL_OPEN) {
                view.offsetTopAndBottom(this.mTopOffset - view.getTop());
                invalidate();
                return;
            }
            if (i == COLLAPSED_FULL_CLOSED) {
                view.offsetTopAndBottom((((this.mBottomOffset + getBottom()) - getTop()) - this.mHandleHeight) - view.getTop());
                invalidate();
                return;
            }
            int top2 = view.getTop();
            int bottom2 = i - top2;
            int i6 = this.mTopOffset;
            if (i < i6) {
                bottom2 = i6 - top2;
            } else if (bottom2 > (((this.mBottomOffset + getBottom()) - getTop()) - this.mHandleHeight) - top2) {
                bottom2 = (((this.mBottomOffset + getBottom()) - getTop()) - this.mHandleHeight) - top2;
            }
            view.offsetTopAndBottom(bottom2);
            Rect rect6 = this.mFrame;
            Rect rect7 = this.mInvalidate;
            view.getHitRect(rect6);
            rect7.set(rect6);
            rect7.union(rect6.left, rect6.top - bottom2, rect6.right, rect6.bottom - bottom2);
            rect7.union(0, rect6.bottom - bottom2, getWidth(), (rect6.bottom - bottom2) + this.mContent.getHeight());
            invalidate(rect7);
            return;
        }
        if (iOrdinal != 3) {
            return;
        }
        if (i == EXPANDED_FULL_OPEN) {
            view.offsetLeftAndRight(this.mTopOffset - view.getLeft());
            invalidate();
            return;
        }
        if (i == COLLAPSED_FULL_CLOSED) {
            view.offsetLeftAndRight(-this.mBottomOffset);
            invalidate();
            return;
        }
        int left2 = view.getLeft();
        int right2 = i - left2;
        int i7 = this.mTopOffset;
        if (i < i7) {
            right2 = i7 - left2;
        } else if (right2 > (((this.mBottomOffset + getRight()) - getLeft()) - this.mHandleWidth) - left2) {
            right2 = (((this.mBottomOffset + getRight()) - getLeft()) - this.mHandleWidth) - left2;
        }
        view.offsetLeftAndRight(right2);
        Rect rect8 = this.mFrame;
        Rect rect9 = this.mInvalidate;
        view.getHitRect(rect8);
        rect9.set(rect8);
        rect9.union(rect8.left - right2, rect8.top, rect8.right - right2, rect8.bottom);
        rect9.union(rect8.right - right2, 0, (rect8.right - right2) + this.mContent.getWidth(), getHeight());
        invalidate(rect9);
    }

    private void prepareContent() {
        if (this.mAnimating) {
            return;
        }
        View view = this.mContent;
        if (view.isLayoutRequested()) {
            measureContent();
        }
        view.getViewTreeObserver().dispatchOnPreDraw();
        if (!view.isHardwareAccelerated()) {
            view.buildDrawingCache();
        }
        view.setVisibility(8);
    }

    public void measureContent() {
        View view = this.mContent;
        if (this.mVertical) {
            int height = this.mHandle.getHeight();
            int bottom = ((getBottom() - getTop()) - height) - this.mTopOffset;
            view.measure(View.MeasureSpec.makeMeasureSpec(getRight() - getLeft(), BasicMeasure.EXACTLY), View.MeasureSpec.makeMeasureSpec(bottom, BasicMeasure.EXACTLY));
            if (this.mOrientation == Orientation.TOP) {
                view.layout(0, bottom - view.getMeasuredHeight(), view.getMeasuredWidth(), bottom);
                return;
            } else {
                view.layout(0, this.mTopOffset + height, view.getMeasuredWidth(), this.mTopOffset + height + view.getMeasuredHeight());
                return;
            }
        }
        int width = this.mHandle.getWidth();
        int right = ((getRight() - getLeft()) - width) - this.mTopOffset;
        view.measure(View.MeasureSpec.makeMeasureSpec(right, BasicMeasure.EXACTLY), View.MeasureSpec.makeMeasureSpec(getBottom() - getTop(), BasicMeasure.EXACTLY));
        if (this.mOrientation == Orientation.RIGHT) {
            int i = this.mTopOffset;
            view.layout(width + i, 0, i + width + view.getMeasuredWidth(), view.getMeasuredHeight());
        } else {
            view.layout(right - view.getMeasuredWidth(), 0, right, view.getMeasuredHeight());
        }
    }

    private void stopTracking() {
        this.mHandle.setPressed(false);
        this.mTracking = false;
        OnDrawerScrollListener onDrawerScrollListener = this.mOnDrawerScrollListener;
        if (onDrawerScrollListener != null) {
            onDrawerScrollListener.onScrollEnded();
        }
        VelocityTracker velocityTracker = this.mVelocityTracker;
        if (velocityTracker != null) {
            velocityTracker.recycle();
            this.mVelocityTracker = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doAnimation() {
        if (this.mAnimating) {
            incrementAnimation();
            if (this.mInvert) {
                if (this.mAnimationPosition >= (this.mVertical ? getHeight() : getWidth()) - this.mTopOffset) {
                    this.mAnimating = false;
                    openDrawer();
                    return;
                }
                float f = this.mAnimationPosition;
                if (f < (-this.mBottomOffset)) {
                    this.mAnimating = false;
                    closeDrawer();
                    return;
                } else {
                    moveHandle((int) f);
                    this.mCurrentAnimationTime += 16;
                    Handler handler = this.mHandler;
                    handler.sendMessageAtTime(handler.obtainMessage(1000), this.mCurrentAnimationTime);
                    return;
                }
            }
            if (this.mAnimationPosition >= (this.mBottomOffset + (this.mVertical ? getHeight() : getWidth())) - 1) {
                this.mAnimating = false;
                closeDrawer();
                return;
            }
            float f2 = this.mAnimationPosition;
            if (f2 < this.mTopOffset) {
                this.mAnimating = false;
                openDrawer();
            } else {
                moveHandle((int) f2);
                this.mCurrentAnimationTime += 16;
                Handler handler2 = this.mHandler;
                handler2.sendMessageAtTime(handler2.obtainMessage(1000), this.mCurrentAnimationTime);
            }
        }
    }

    private void incrementAnimation() {
        long jUptimeMillis = SystemClock.uptimeMillis();
        float f = (jUptimeMillis - this.mAnimationLastTime) / 1000.0f;
        float f2 = this.mAnimationPosition;
        float f3 = this.mAnimatedVelocity;
        float f4 = this.mAnimatedAcceleration;
        this.mAnimationPosition = f2 + (f3 * f) + (0.5f * f4 * f * f);
        this.mAnimatedVelocity = f3 + (f4 * f);
        this.mAnimationLastTime = jUptimeMillis;
    }

    public void toggle() {
        if (!this.mExpanded) {
            openDrawer();
        } else {
            closeDrawer();
        }
        invalidate();
        requestLayout();
    }

    public void animateToggle() {
        if (!this.mExpanded) {
            animateOpen();
        } else {
            animateClose();
        }
    }

    public void open() {
        openDrawer();
        invalidate();
        requestLayout();
        sendAccessibilityEvent(32);
    }

    public void close() {
        closeDrawer();
        invalidate();
        requestLayout();
    }

    public void animateClose() {
        prepareContent();
        OnDrawerScrollListener onDrawerScrollListener = this.mOnDrawerScrollListener;
        if (onDrawerScrollListener != null) {
            onDrawerScrollListener.onScrollStarted();
        }
        animateClose(getSide());
        if (onDrawerScrollListener != null) {
            onDrawerScrollListener.onScrollEnded();
        }
    }

    public void animateOpen() {
        prepareContent();
        OnDrawerScrollListener onDrawerScrollListener = this.mOnDrawerScrollListener;
        if (onDrawerScrollListener != null) {
            onDrawerScrollListener.onScrollStarted();
        }
        animateOpen(getSide());
        sendAccessibilityEvent(32);
        if (onDrawerScrollListener != null) {
            onDrawerScrollListener.onScrollEnded();
        }
    }

    @Override // android.view.View
    public void onInitializeAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        super.onInitializeAccessibilityEvent(accessibilityEvent);
        accessibilityEvent.setClassName(AbaSlidingDrawer.class.getName());
    }

    @Override // android.view.View
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo accessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(accessibilityNodeInfo);
        accessibilityNodeInfo.setClassName(AbaSlidingDrawer.class.getName());
    }

    private void closeDrawer() {
        moveHandle(COLLAPSED_FULL_CLOSED);
        this.mContent.setVisibility(8);
        this.mContent.destroyDrawingCache();
        if (this.mExpanded) {
            this.mExpanded = false;
            OnDrawerCloseListener onDrawerCloseListener = this.mOnDrawerCloseListener;
            if (onDrawerCloseListener != null) {
                onDrawerCloseListener.onDrawerClosed();
            }
        }
    }

    private void openDrawer() {
        moveHandle(EXPANDED_FULL_OPEN);
        this.mContent.setVisibility(0);
        if (this.mExpanded) {
            return;
        }
        this.mExpanded = true;
        OnDrawerOpenListener onDrawerOpenListener = this.mOnDrawerOpenListener;
        if (onDrawerOpenListener != null) {
            onDrawerOpenListener.onDrawerOpened();
        }
    }

    public void setOnDrawerOpenListener(OnDrawerOpenListener onDrawerOpenListener) {
        this.mOnDrawerOpenListener = onDrawerOpenListener;
    }

    public void setOnDrawerCloseListener(OnDrawerCloseListener onDrawerCloseListener) {
        this.mOnDrawerCloseListener = onDrawerCloseListener;
    }

    public void setOnDrawerScrollListener(OnDrawerScrollListener onDrawerScrollListener) {
        this.mOnDrawerScrollListener = onDrawerScrollListener;
    }

    public View getHandle() {
        return this.mHandle;
    }

    public int getHandleSize() {
        return this.mVertical ? this.mHandle.getHeight() : this.mHandle.getWidth();
    }

    public View getContent() {
        return this.mContent;
    }

    public void unlock() {
        this.mLocked = false;
    }

    public void lock() {
        this.mLocked = true;
    }

    public boolean isOpened() {
        return this.mExpanded;
    }

    public boolean isMoving() {
        return this.mTracking || this.mAnimating;
    }

    public int getBottomOffset() {
        return this.mBottomOffset;
    }

    public void setBottomOffset(int i) {
        this.mBottomOffset = i;
        invalidate();
    }

    public int getTopOffset() {
        return this.mTopOffset;
    }

    public void setTopOffset(int i) {
        this.mTopOffset = i;
        invalidate();
    }

    public boolean isAllowSingleTap() {
        return this.mAllowSingleTap;
    }

    public void setAllowSingleTap(boolean z) {
        this.mAllowSingleTap = z;
    }

    public boolean isAnimateOnClick() {
        return this.mAnimateOnClick;
    }

    public void setAnimateOnClick(boolean z) {
        this.mAnimateOnClick = z;
    }

    private class DrawerToggler implements View.OnClickListener {
        private DrawerToggler() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (AbaSlidingDrawer.this.mLocked) {
                return;
            }
            if (AbaSlidingDrawer.this.mAnimateOnClick) {
                AbaSlidingDrawer.this.animateToggle();
            } else {
                AbaSlidingDrawer.this.toggle();
            }
        }
    }

    private class SlidingHandler extends Handler {
        private SlidingHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            if (message.what != 1000) {
                return;
            }
            AbaSlidingDrawer.this.doAnimation();
        }
    }

    public enum Side {
        TOP(0),
        LEFT(1),
        BOTTOM(2),
        RIGHT(3),
        FRONT(4),
        BACK(5),
        CENTER(6);

        public final int value;

        Side(int i) {
            this.value = i;
        }

        public static Side getByValue(int i) {
            for (Side side : values()) {
                if (side.value == i) {
                    return side;
                }
            }
            throw new IllegalArgumentException("There is no 'Side' enum with this value");
        }
    }

    public enum Orientation {
        TOP(0),
        LEFT(1),
        BOTTOM(2),
        RIGHT(3);

        public final int value;

        Orientation(int i) {
            this.value = i;
        }

        public static Orientation getByValue(int i) {
            for (Orientation orientation : values()) {
                if (orientation.value == i) {
                    return orientation;
                }
            }
            throw new IllegalArgumentException("There is no 'Orientation' enum with this value");
        }
    }
}
