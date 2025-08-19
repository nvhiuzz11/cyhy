package com.wuxiaolong.pullloadmorerecyclerview;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

/* loaded from: classes2.dex */
public class RecyclerViewOnScroll extends RecyclerView.OnScrollListener {
    private PullLoadMoreRecyclerView mPullLoadMoreRecyclerView;

    public RecyclerViewOnScroll(PullLoadMoreRecyclerView pullLoadMoreRecyclerView) {
        this.mPullLoadMoreRecyclerView = pullLoadMoreRecyclerView;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.OnScrollListener
    public void onScrolled(RecyclerView recyclerView, int i, int i2) {
        int iFindFirstCompletelyVisibleItemPosition;
        int iFindMax;
        super.onScrolled(recyclerView, i, i2);
        RecyclerView.LayoutManager layoutManager = recyclerView.getLayoutManager();
        int itemCount = layoutManager.getItemCount();
        if (layoutManager instanceof GridLayoutManager) {
            GridLayoutManager gridLayoutManager = (GridLayoutManager) layoutManager;
            iFindFirstCompletelyVisibleItemPosition = gridLayoutManager.findFirstCompletelyVisibleItemPosition();
            iFindMax = gridLayoutManager.findLastCompletelyVisibleItemPosition();
            if (iFindMax == -1) {
                iFindMax = gridLayoutManager.findLastVisibleItemPosition();
            }
        } else if (layoutManager instanceof LinearLayoutManager) {
            LinearLayoutManager linearLayoutManager = (LinearLayoutManager) layoutManager;
            iFindFirstCompletelyVisibleItemPosition = linearLayoutManager.findFirstCompletelyVisibleItemPosition();
            iFindMax = linearLayoutManager.findLastCompletelyVisibleItemPosition();
            if (iFindMax == -1) {
                iFindMax = linearLayoutManager.findLastVisibleItemPosition();
            }
        } else if (layoutManager instanceof StaggeredGridLayoutManager) {
            StaggeredGridLayoutManager staggeredGridLayoutManager = (StaggeredGridLayoutManager) layoutManager;
            int[] iArr = new int[staggeredGridLayoutManager.getSpanCount()];
            staggeredGridLayoutManager.findLastCompletelyVisibleItemPositions(iArr);
            iFindMax = findMax(iArr);
            iFindFirstCompletelyVisibleItemPosition = staggeredGridLayoutManager.findFirstVisibleItemPositions(iArr)[0];
        } else {
            iFindFirstCompletelyVisibleItemPosition = 0;
            iFindMax = 0;
        }
        if (iFindFirstCompletelyVisibleItemPosition == 0 || iFindFirstCompletelyVisibleItemPosition == -1) {
            if (this.mPullLoadMoreRecyclerView.getPullRefreshEnable()) {
                this.mPullLoadMoreRecyclerView.setSwipeRefreshEnable(true);
            }
        } else {
            this.mPullLoadMoreRecyclerView.setSwipeRefreshEnable(false);
        }
        if (this.mPullLoadMoreRecyclerView.getPushRefreshEnable() && !this.mPullLoadMoreRecyclerView.isRefresh() && this.mPullLoadMoreRecyclerView.isHasMore() && iFindMax == itemCount - 1 && !this.mPullLoadMoreRecyclerView.isLoadMore()) {
            if (i > 0 || i2 > 0) {
                this.mPullLoadMoreRecyclerView.setIsLoadMore(true);
                this.mPullLoadMoreRecyclerView.loadMore();
            }
        }
    }

    private int findMax(int[] iArr) {
        int i = iArr[0];
        for (int i2 : iArr) {
            if (i2 > i) {
                i = i2;
            }
        }
        return i;
    }
}
