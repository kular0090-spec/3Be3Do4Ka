
package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.net.Uri;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;

import org.telegram.messenger.R;

public class LoginBackgroundVideo extends FrameLayout {

    private TextureView textureView;
    private MediaPlayer mediaPlayer;
    private Surface videoSurface;

    private boolean isPrepared = false;
    private boolean playbackAllowed = true;

    public LoginBackgroundVideo(Context context) {
        super(context);

        setBackgroundColor(Color.BLACK);

        textureView = new TextureView(context);
        addView(textureView, new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
        ));

        View overlay = new View(context);
        overlay.setBackgroundColor(0x55000000);
        addView(overlay, new FrameLayout.LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
        ));

        textureView.setSurfaceTextureListener(
                new TextureView.SurfaceTextureListener() {
                    @Override
                    public void onSurfaceTextureAvailable(
                            SurfaceTexture surface, int width, int height) {
                        startVideo(surface);
                    }

                    @Override
                    public void onSurfaceTextureSizeChanged(
                            SurfaceTexture surface, int width, int height) {
                    }

                    @Override
                    public boolean onSurfaceTextureDestroyed(
                            SurfaceTexture surface) {
                        releasePlayer();
                        return true;
                    }

                    @Override
                    public void onSurfaceTextureUpdated(SurfaceTexture surface) {
                    }
                }
        );
    }

    private void startVideo(SurfaceTexture surfaceTexture) {
        releasePlayer();

        try {
            videoSurface = new Surface(surfaceTexture);
            mediaPlayer = new MediaPlayer();

            mediaPlayer.setSurface(videoSurface);

            Uri videoUri = Uri.parse(
                    "android.resource://" + getContext().getPackageName()
                            + "/" + R.raw.login_background
            );

            mediaPlayer.setDataSource(getContext(), videoUri);
            mediaPlayer.setLooping(true);
            mediaPlayer.setVolume(0f, 0f);

            mediaPlayer.setOnPreparedListener(player -> {
                if (mediaPlayer == player) {
                    isPrepared = true;

                    if (playbackAllowed) {
                        player.start();
                    }
                }
            });

            mediaPlayer.prepareAsync();

        } catch (Exception e) {
            releasePlayer();
        }
    }

    public void pauseVideo() {
        playbackAllowed = false;

        if (mediaPlayer != null && isPrepared
                && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    public void resumeVideo() {
        playbackAllowed = true;

        if (mediaPlayer != null && isPrepared
                && !mediaPlayer.isPlaying()) {
            mediaPlayer.start();
        }
    }

    public void releasePlayer() {
        isPrepared = false;

        if (mediaPlayer != null) {
            try {
                mediaPlayer.stop();
            } catch (Exception ignored) {
            }

            mediaPlayer.release();
            mediaPlayer = null;
        }

        if (videoSurface != null) {
            videoSurface.release();
            videoSurface = null;
        }
    }
}
