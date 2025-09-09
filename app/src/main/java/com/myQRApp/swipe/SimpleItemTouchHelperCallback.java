//package com.myQRApp.swipe;
//
//import androidx.annotation.NonNull;
//import androidx.recyclerview.widget.ItemTouchHelper;
//import androidx.recyclerview.widget.RecyclerView;
//
//import com.myQRApp.ui.fragment.FavFragment;
//
//
//public class SimpleItemTouchHelperCallback extends ItemTouchHelper.Callback {
//
//    private final ItemTouchHelperAdapter mAdapter;
//
//    public SimpleItemTouchHelperCallback(ItemTouchHelperAdapter adapter) {
//        mAdapter = adapter;
//    }
//
//    @Override
//    public boolean isLongPressDragEnabled() {
//        return true;
//    }
//
//    @Override
//    public boolean isItemViewSwipeEnabled() {
//        return true;
//    }
//
//    @Override
//    public int getMovementFlags(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
//        int dragFlags = ItemTouchHelper.UP | ItemTouchHelper.DOWN;
//        int swipeFlags = ItemTouchHelper.START | ItemTouchHelper.END;
//        return makeMovementFlags(dragFlags, swipeFlags);
//    }
//
//    /**
//     * @noinspection deprecation, deprecation , RedundantSuppression
//     */
//    @Override
//    public boolean onMove(@NonNull RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder,
//                          RecyclerView.ViewHolder target) {
//        mAdapter.onItemMove(viewHolder.getAdapterPosition(), target.getAdapterPosition());
//        return true;
//    }
//
//    /**
//     * @noinspection deprecation
//     */
//    @Override
//    public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
//        mAdapter.onItemDismiss(viewHolder.getAdapterPosition());
//    }
//
//    @Override
//    public void onSelectedChanged(RecyclerView.ViewHolder viewHolder, int actionState) {
//        if (actionState != ItemTouchHelper.ACTION_STATE_IDLE) {
//            if (viewHolder instanceof FavFragment.FavouriteAdapter.EmiViewHolder) {
//                FavFragment.FavouriteAdapter.EmiViewHolder myViewHolder =
//                        (FavFragment.FavouriteAdapter.EmiViewHolder) viewHolder;
//                mAdapter.onRowSelected(myViewHolder);
//            }
//        }
//        super.onSelectedChanged(viewHolder, actionState);
//    }
//
//    @Override
//    public void clearView(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
//        super.clearView(recyclerView, viewHolder);
//        if (viewHolder instanceof FavFragment.FavouriteAdapter.EmiViewHolder) {
//            FavFragment.FavouriteAdapter.EmiViewHolder myViewHolder =
//                    (FavFragment.FavouriteAdapter.EmiViewHolder) viewHolder;
//            mAdapter.onRowClear(myViewHolder);
//        }
//    }
//
//
//}
