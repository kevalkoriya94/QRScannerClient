package com.myQRApp.utils;

import android.graphics.Bitmap;

import androidx.camera.core.ImageProxy;

import java.nio.ByteBuffer;
/**
 * An interface to process the images with different vision detectors and custom image models.
 */
public interface VisionImageProcessor {

    /**
     * Processes a bitmap image.
     */
    void processBitmap(Bitmap bitmap, GraphicOverlay graphicOverlay);

    /**
     * Processes ByteBuffer image data, e.g. used for Camera1 live preview case.
     */
    void processByteBuffer(
            ByteBuffer data, FrameMetadata frameMetadata, GraphicOverlay graphicOverlay)
    ;

    /**
     * Processes ImageProxy image data, e.g. used for CameraX live preview case.
     */
    void processImageProxy(ImageProxy image, GraphicOverlay graphicOverlay);

    /**
     * Stops the underlying machine learning model and release resources.
     */
    void stop();
}
