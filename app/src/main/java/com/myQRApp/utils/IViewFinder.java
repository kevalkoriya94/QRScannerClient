package com.myQRApp.utils;

import android.graphics.Rect;

public interface IViewFinder {
    Rect getFramingRect();

    int getWidth();

    int getHeight();
}
