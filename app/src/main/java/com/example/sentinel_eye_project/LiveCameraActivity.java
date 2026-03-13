package com.example.sentinel_eye_project;



import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.*;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;
import com.google.mediapipe.framework.image.BitmapImageBuilder;
import com.google.mediapipe.framework.image.MPImage;
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.vision.handlandmarker.*;

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;

public class LiveCameraActivity extends AppCompatActivity {

    private PreviewView previewView;
    private TextView statusText;

    private HandLandmarker handLandmarker;
    private MediaPlayer mediaPlayer;

    private long lastTriggerTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_live_camera);

        previewView = findViewById(R.id.previewView);
        statusText = findViewById(R.id.statusText);

        setupMediaPipe();

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
        ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    100
            );

        } else {
            startCamera();
        }
    }

    // ================= CAMERA =================

    private void startCamera() {

        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(this);

        future.addListener(() -> {

            try {

                ProcessCameraProvider provider = future.get();

                Preview preview = new Preview.Builder().build();

                preview.setSurfaceProvider(
                        previewView.getSurfaceProvider()
                );

                ImageAnalysis analysis =
                        new ImageAnalysis.Builder()
                                .setBackpressureStrategy(
                                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build();

                analysis.setAnalyzer(
                        Executors.newSingleThreadExecutor(),
                        this::processFrame
                );

                CameraSelector selector =
                        CameraSelector.DEFAULT_FRONT_CAMERA;

                provider.unbindAll();

                provider.bindToLifecycle(
                        this,
                        selector,
                        preview,
                        analysis
                );

            } catch (ExecutionException | InterruptedException e) {
                e.printStackTrace();
            }

        }, ContextCompat.getMainExecutor(this));
    }

    // ================= MEDIAPIPE =================

    private void setupMediaPipe() {

        BaseOptions baseOptions =
                BaseOptions.builder()
                        .setModelAssetPath("hand_landmarker.task")
                        .build();

        HandLandmarkerOptions options =
                HandLandmarkerOptions.builder()
                        .setBaseOptions(baseOptions)
                        .setNumHands(1)
                        .build();

        handLandmarker =
                HandLandmarker.createFromOptions(this, options);
    }

    // ================= FRAME PROCESS =================

    private void processFrame(ImageProxy imageProxy) {

        Bitmap bitmap = ImageUtils.imageProxyToBitmap(imageProxy);

        MPImage mpImage =
                new BitmapImageBuilder(bitmap).build();

        HandLandmarkerResult result =
                handLandmarker.detect(mpImage);

        if (!result.landmarks().isEmpty()) {

            List<NormalizedLandmark> landmarks =
                    result.landmarks().get(0);

            boolean openPalm = isOpenPalm(landmarks);

            runOnUiThread(() -> {

                if (openPalm) {
                    statusText.setText("Status: Neutral");
                } else {
                    statusText.setText("Status: HELP DETECTED");
                    triggerEmergency();
                }

            });
        }

        imageProxy.close();
    }

    // ================= GESTURE =================

    private boolean isOpenPalm(List<NormalizedLandmark> landmarks) {

        int[] tips = {8, 12, 16, 20};

        for (int tip : tips) {

            if (landmarks.get(tip).y()
                    > landmarks.get(tip - 2).y()) {

                return false;
            }
        }

        return true;
    }

    // ================= EMERGENCY =================

    private void triggerEmergency() {

        if (System.currentTimeMillis() - lastTriggerTime < 8000)
            return;

        lastTriggerTime = System.currentTimeMillis();

        playSiren();
    }

    private void playSiren() {

        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(
                    this,
                    R.raw.siren
            );
        }

        mediaPlayer.start();
    }

    // ================= PERMISSION =================

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == 100 &&
                grantResults.length > 0 &&
                grantResults[0]
                        == PackageManager.PERMISSION_GRANTED) {

            startCamera();
        }
    }
}