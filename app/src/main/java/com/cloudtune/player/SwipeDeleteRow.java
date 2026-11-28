package com.cloudtune.player;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * Pure-Android iOS-style swipe-left-to-delete row container (AIDE / API 23+ compatible).
 */
final class SwipeDeleteRow extends FrameLayout {
    interface Listener {
        void onRowClick();
        void onDeleteClick();
        void onOpenChanged(SwipeDeleteRow row, boolean opened);
    }

    private final View contentView;
    private final TextView deleteButton;
    private final int actionWidth;
    private final int touchSlop;
    private Listener listener;
    private boolean swipeEnabled = true;
    private boolean opened = false;
    private boolean swiping = false;
    private boolean intercepting = false;
    private boolean downOnDelete = false;
    private float downX;
    private float downY;
    private float startTx;

    SwipeDeleteRow(Context context, View content, int actionWidthPx, int gapPx, int cornerRadiusPx) {
        super(context);
        this.contentView = content;
        this.actionWidth = actionWidthPx;
        this.touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setClipChildren(false);
        setClipToPadding(false);

        deleteButton = new TextView(context);
        deleteButton.setText("删除");
        deleteButton.setTextSize(14);
        deleteButton.setTextColor(Color.WHITE);
        deleteButton.setTypeface(Typeface.create("sans-serif-medium", 0));
        deleteButton.setGravity(Gravity.CENTER);
        deleteButton.setContentDescription("删除本地歌曲");
        deleteButton.setBackground(GlassStyle.deleteGlass(context, cornerRadiusPx));
        deleteButton.setAlpha(0f);
        deleteButton.setVisibility(View.INVISIBLE);

        FrameLayout.LayoutParams delLp = new FrameLayout.LayoutParams(
                actionWidthPx - gapPx, FrameLayout.LayoutParams.MATCH_PARENT, Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        addView(deleteButton, delLp);

        FrameLayout.LayoutParams contentLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
        addView(contentView, contentLp);

        deleteButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (opened && listener != null) {
                    listener.onDeleteClick();
                }
            }
        });
    }

    void setListener(Listener l) {
        this.listener = l;
    }

    void setSwipeEnabled(boolean enabled) {
        this.swipeEnabled = enabled;
        if (!enabled) {
            closeImmediate();
        }
    }

    boolean isOpened() {
        return opened;
    }

    void closeAnimated() {
        if (!opened && Math.abs(contentView.getTranslationX()) < 1f) {
            return;
        }
        opened = false;
        animateTo(0f);
        if (listener != null) {
            listener.onOpenChanged(this, false);
        }
    }

    void closeImmediate() {
        contentView.animate().cancel();
        deleteButton.animate().cancel();
        opened = false;
        contentView.setTranslationX(0f);
        contentView.setAlpha(1f);
        deleteButton.setAlpha(0f);
        deleteButton.setVisibility(View.INVISIBLE);
    }

    void openImmediate() {
        if (!swipeEnabled) return;
        contentView.animate().cancel();
        deleteButton.animate().cancel();
        opened = true;
        contentView.setTranslationX(-actionWidth);
        deleteButton.setVisibility(View.VISIBLE);
        deleteButton.setAlpha(1f);
    }

    private void animateTo(final float targetTx) {
        contentView.animate().cancel();
        deleteButton.animate().cancel();
        final boolean opening = targetTx < -1f;
        if (opening) {
            deleteButton.setVisibility(View.VISIBLE);
        }
        contentView.animate()
                .translationX(targetTx)
                .setDuration(190)
                .setInterpolator(new DecelerateInterpolator())
                .start();
        deleteButton.animate()
                .alpha(opening ? 1f : 0f)
                .setDuration(170)
                .withEndAction(new Runnable() {
                    public void run() {
                        if (!opening && !opened) {
                            deleteButton.setVisibility(View.INVISIBLE);
                        }
                    }
                })
                .start();
    }

    private boolean isTouchInsideDelete(MotionEvent ev) {
        if (!opened || deleteButton.getVisibility() != View.VISIBLE) return false;
        float x = ev.getX();
        return x >= getWidth() - actionWidth;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (!swipeEnabled) {
            return false;
        }
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downX = ev.getRawX();
            downY = ev.getRawY();
            startTx = contentView.getTranslationX();
            swiping = false;
            intercepting = false;
            downOnDelete = isTouchInsideDelete(ev);
            return false;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            float dx = ev.getRawX() - downX;
            float dy = ev.getRawY() - downY;
            if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 1.15f) {
                if (dx < 0 || opened || startTx < -1f) {
                    swiping = true;
                    intercepting = true;
                    contentView.setAlpha(1f);
                    ViewParent parent = getParent();
                    if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (!swipeEnabled) {
            if (action == MotionEvent.ACTION_DOWN) {
                downX = ev.getRawX();
                downY = ev.getRawY();
                contentView.setAlpha(0.84f);
                return true;
            }
            if (action == MotionEvent.ACTION_UP) {
                contentView.setAlpha(1f);
                if (Math.abs(ev.getRawX() - downX) <= touchSlop && Math.abs(ev.getRawY() - downY) <= touchSlop) {
                    if (listener != null) listener.onRowClick();
                }
                return true;
            }
            if (action == MotionEvent.ACTION_CANCEL) {
                contentView.setAlpha(1f);
                return true;
            }
            return true;
        }
        switch (action) {
            case MotionEvent.ACTION_DOWN:
                downX = ev.getRawX();
                downY = ev.getRawY();
                startTx = contentView.getTranslationX();
                swiping = false;
                intercepting = false;
                downOnDelete = isTouchInsideDelete(ev);
                if (!opened) contentView.setAlpha(0.86f);
                return true;

            case MotionEvent.ACTION_MOVE: {
                float dx = ev.getRawX() - downX;
                float dy = ev.getRawY() - downY;
                if (!swiping) {
                    if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 1.15f) {
                        if (dx < 0 || opened || startTx < -1f) {
                            swiping = true;
                            intercepting = true;
                            contentView.setAlpha(1f);
                            ViewParent parent = getParent();
                            if (parent != null) parent.requestDisallowInterceptTouchEvent(true);
                        }
                    }
                }
                if (swiping) {
                    float tx = startTx + dx;
                    if (tx > 0f) tx = 0f;
                    if (tx < -actionWidth) {
                        float over = -actionWidth - tx;
                        tx = -actionWidth - over * 0.2f;
                    }
                    contentView.animate().cancel();
                    deleteButton.animate().cancel();
                    contentView.setTranslationX(tx);
                    float progress = Math.min(1f, Math.max(0f, -tx / (float) Math.max(1, actionWidth)));
                    deleteButton.setVisibility(progress > 0.02f ? View.VISIBLE : View.INVISIBLE);
                    deleteButton.setAlpha(progress);
                    return true;
                }
                return true;
            }

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL: {
                contentView.setAlpha(1f);
                ViewParent parent = getParent();
                if (parent != null) parent.requestDisallowInterceptTouchEvent(false);
                if (swiping || intercepting) {
                    float curTx = contentView.getTranslationX();
                    boolean shouldOpen = (-curTx) > actionWidth * 0.38f;
                    opened = shouldOpen;
                    animateTo(shouldOpen ? -actionWidth : 0f);
                    if (listener != null) {
                        listener.onOpenChanged(this, opened);
                    }
                    swiping = false;
                    intercepting = false;
                    return true;
                }
                if (action == MotionEvent.ACTION_UP) {
                    if (opened) {
                        if (downOnDelete && isTouchInsideDelete(ev)) {
                            if (listener != null) listener.onDeleteClick();
                        } else {
                            closeAnimated();
                        }
                    } else if (Math.abs(ev.getRawX() - downX) <= touchSlop && Math.abs(ev.getRawY() - downY) <= touchSlop) {
                        if (listener != null) listener.onRowClick();
                    }
                }
                return true;
            }
        }
        return super.onTouchEvent(ev);
    }
}
