package soft.shuban.com.audioplayer;

import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.os.Build;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import android.support.v7.app.AppCompatActivity;

import java.io.IOException;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText audioUrlInput;
    private Button playButton;
    private Button pauseButton;
    private Button stopButton;
    private Button loadButton;
    private Button pickFileButton;
    private SeekBar seekBar;
    private TextView titleText;
    private TextView currentTimeText;
    private TextView durationText;

    private MediaPlayer mediaPlayer;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isPrepared = false;
    private boolean userSeeking = false;

    // Public sample MP3 used as the initial demo source. Replace it with your own URL.
    private static final int REQUEST_PICK_AUDIO = 100;

    private static final String SAMPLE_AUDIO_URL =
            "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3";

    private final Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && isPrepared && !userSeeking) {
                try {
                    int position = mediaPlayer.getCurrentPosition();
                    seekBar.setProgress(position);
                    currentTimeText.setText(formatTime(position));
                } catch (IllegalStateException ignored) {
                    // Player may have been released while this callback was queued.
                }
            }
            handler.postDelayed(this, 500);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        audioUrlInput = findViewById(R.id.audioUrlInput);
        playButton = findViewById(R.id.buttonPlay);
        pauseButton = findViewById(R.id.buttonPause);
        stopButton = findViewById(R.id.buttonStop);
        loadButton = findViewById(R.id.buttonLoad);
        pickFileButton = findViewById(R.id.buttonPickFile);
        seekBar = findViewById(R.id.seekBar);
        titleText = findViewById(R.id.titleText);
        currentTimeText = findViewById(R.id.currentTimeText);
        durationText = findViewById(R.id.durationText);

        audioUrlInput.setText(SAMPLE_AUDIO_URL);

        loadButton.setOnClickListener(v -> loadAudio(audioUrlInput.getText().toString().trim()));
        pickFileButton.setOnClickListener(v -> pickLocalAudio());
        playButton.setOnClickListener(v -> playAudio());
        pauseButton.setOnClickListener(v -> pauseAudio());
        stopButton.setOnClickListener(v -> stopAudio());

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (fromUser) {
                    currentTimeText.setText(formatTime(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
                userSeeking = true;
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                if (mediaPlayer != null && isPrepared) {
                    try {
                        mediaPlayer.seekTo(bar.getProgress());
                    } catch (IllegalStateException e) {
                        showMessage("Unable to seek in this audio.");
                    }
                }
                userSeeking = false;
            }
        });

        handler.post(progressRunnable);
        loadAudio(SAMPLE_AUDIO_URL);
    }

    private void pickLocalAudio() {
        Intent intent = new Intent(Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT
                ? Intent.ACTION_OPEN_DOCUMENT : Intent.ACTION_GET_CONTENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("audio/*");
        startActivityForResult(intent, REQUEST_PICK_AUDIO);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_AUDIO && resultCode == RESULT_OK && data != null) {
            Uri audioUri = data.getData();
            if (audioUri != null) {
                loadAudio(audioUri.toString());
                titleText.setText("Loading selected audio…");
            }
        }
    }

    private void loadAudio(String source) {
        if (source == null || source.length() == 0) {
            showMessage("Enter an audio URL.");
            return;
        }

        releasePlayer();
        isPrepared = false;
        seekBar.setProgress(0);
        seekBar.setEnabled(false);
        playButton.setEnabled(false);
        pauseButton.setEnabled(false);
        stopButton.setEnabled(false);
        currentTimeText.setText("00:00");
        durationText.setText("--:--");
        titleText.setText("Loading audio…");

        MediaPlayer player = new MediaPlayer();
        mediaPlayer = player;

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                player.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build());
            } else {
                player.setAudioStreamType(AudioManager.STREAM_MUSIC);
            }

            player.setOnPreparedListener(preparedPlayer -> {
                if (mediaPlayer != preparedPlayer) return;
                isPrepared = true;
                int duration = preparedPlayer.getDuration();
                seekBar.setMax(Math.max(duration, 1));
                seekBar.setEnabled(true);
                durationText.setText(formatTime(duration));
                titleText.setText("Ready to play");
                playButton.setEnabled(true);
                pauseButton.setEnabled(true);
                stopButton.setEnabled(true);
                preparedPlayer.start();
                titleText.setText("Now playing");
            });

            player.setOnCompletionListener(completedPlayer -> {
                if (mediaPlayer != completedPlayer) return;
                seekBar.setProgress(seekBar.getMax());
                currentTimeText.setText(formatTime(completedPlayer.getDuration()));
                titleText.setText("Playback completed");
                playButton.setText("Replay");
            });

            player.setOnErrorListener((errorPlayer, what, extra) -> {
                if (mediaPlayer == errorPlayer) {
                    titleText.setText("Playback error");
                    showMessage("Could not play this audio. Check the URL and network.");
                    releasePlayer();
                    resetControls();
                }
                return true;
            });

            Uri uri = Uri.parse(source);
            player.setDataSource(this, uri);
            player.prepareAsync();
        } catch (IOException | IllegalArgumentException | SecurityException e) {
            titleText.setText("Unable to load audio");
            showMessage("Invalid or unreachable audio source.");
            releasePlayer();
            resetControls();
        }
    }

    private void playAudio() {
        if (mediaPlayer == null || !isPrepared) {
            showMessage("Load an audio source first.");
            return;
        }
        try {
            if (mediaPlayer.getCurrentPosition() >= mediaPlayer.getDuration()) {
                mediaPlayer.seekTo(0);
            }
            mediaPlayer.start();
            titleText.setText("Now playing");
            playButton.setText("Play");
        } catch (IllegalStateException e) {
            showMessage("Audio is not ready to play.");
        }
    }

    private void pauseAudio() {
        if (mediaPlayer != null && isPrepared) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                    titleText.setText("Paused");
                }
            } catch (IllegalStateException e) {
                showMessage("Unable to pause playback.");
            }
        }
    }

    private void stopAudio() {
        if (mediaPlayer != null && isPrepared) {
            try {
                mediaPlayer.pause();
                mediaPlayer.seekTo(0);
                seekBar.setProgress(0);
                currentTimeText.setText("00:00");
                titleText.setText("Stopped");
            } catch (IllegalStateException e) {
                showMessage("Unable to stop playback.");
            }
        }
    }

    private void resetControls() {
        isPrepared = false;
        seekBar.setEnabled(false);
        playButton.setEnabled(false);
        pauseButton.setEnabled(false);
        stopButton.setEnabled(false);
        seekBar.setProgress(0);
        currentTimeText.setText("00:00");
        durationText.setText("--:--");
    }

    private void releasePlayer() {
        if (mediaPlayer != null) {
            try {
                mediaPlayer.setOnPreparedListener(null);
                mediaPlayer.setOnCompletionListener(null);
                mediaPlayer.setOnErrorListener(null);
                mediaPlayer.reset();
                mediaPlayer.release();
            } catch (IllegalStateException ignored) {
                // Player was already released.
            }
            mediaPlayer = null;
        }
        isPrepared = false;
    }

    private String formatTime(int milliseconds) {
        int totalSeconds = Math.max(milliseconds, 0) / 1000;
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }

    private void showMessage(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (mediaPlayer != null && isPrepared) {
            try {
                if (mediaPlayer.isPlaying()) mediaPlayer.pause();
            } catch (IllegalStateException ignored) {
            }
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(progressRunnable);
        releasePlayer();
        super.onDestroy();
    }
}
