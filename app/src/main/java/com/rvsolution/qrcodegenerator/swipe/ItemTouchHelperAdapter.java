package com.rvsolution.qrcodegenerator.swipe;


import com.rvsolution.qrcodegenerator.ui.fragment.FavFragment;

public interface ItemTouchHelperAdapter {

    boolean onItemMove(int fromPosition, int toPosition);
    void onItemDismiss(int position);
    void onRowSelected(FavFragment.FavouriteAdapter.EmiViewHolder myViewHolder);
    void onRowClear(FavFragment.FavouriteAdapter.EmiViewHolder myViewHolder);
}
