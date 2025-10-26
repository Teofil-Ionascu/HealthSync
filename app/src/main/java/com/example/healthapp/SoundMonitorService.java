package com.example.healthapp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

public class SoundMonitorService extends Service {

    private static final int SAMPLE_RATE = 44100;
    private boolean isMonitoring = false;
    private Handler handler = new Handler();

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startMonitoring();
        return START_STICKY;
    }

    private void startMonitoring() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                stopSelf();
                return;
            }
        }

        String channelId = "monitoring";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Monitoring Service", NotificationManager.IMPORTANCE_LOW);
            ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(this, channelId)
                .setContentTitle("Sound Monitoring")
                .setContentText("Monitoring sound level in background...")
                .setSmallIcon(R.drawable.monitoring_sound)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build();

        startForeground(1001, notification);

        new Thread(() -> {
            int bufferSize = AudioRecord.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
            );

            if (bufferSize == AudioRecord.ERROR_BAD_VALUE || bufferSize == AudioRecord.ERROR || bufferSize <= 0) {
                android.util.Log.e("SoundMonitorService", "Invalid buffer size: " + bufferSize);
                stopSelf();
                return;
            }

            AudioRecord recorder = new AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize
            );

            if (recorder.getState() != AudioRecord.STATE_INITIALIZED) {
                android.util.Log.e("SoundMonitorService", "AudioRecord not initialized");
                recorder.release();
                stopSelf();
                return;
            }


            byte[] buffer = new byte[bufferSize];
            recorder.startRecording();

            if (recorder.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING) {
                recorder.release();
                stopSelf();
                return;
            }

            isMonitoring = true;

            long startTime = System.currentTimeMillis();
            long maxRunTime = 10 * 60 * 1000; // 10 minutes

            while (isMonitoring && !Thread.interrupted()) {
                if (System.currentTimeMillis() - startTime > maxRunTime) {
                    break;
                }
                int read = recorder.read(buffer, 0, buffer.length);
                int maxAmplitude = 0;

                for (int i = 0; i < read - 1; i += 2) {
                    int value = (buffer[i] & 0xFF) | (buffer[i + 1] << 8);
                    if (value > maxAmplitude) {
                        maxAmplitude = value;
                    }
                }

                sendSoundLevel(maxAmplitude);

                if (maxAmplitude > 16000) {
                    sendHighSoundNotification(maxAmplitude);
                }

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            recorder.stop();
            recorder.release();
        }).start();
    }


    private void sendSoundLevel(int amplitude) {
        Intent intent = new Intent("com.example.healthapp.SOUND_LEVEL_UPDATED");
        intent.putExtra("soundLevel", amplitude);
        LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
    }

    private void sendHighSoundNotification(int amplitude) {
        String channelId = "sound_alerts";
        String title = "High Sound Alert";
        String message = "Sound level is too high: " + amplitude;

        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Sound Alerts", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Notifies when sound level exceeds safe threshold");
            notificationManager.createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(this, channelId)
                .setContentTitle(title)
                .setContentText(message)
                .setSmallIcon(R.drawable.monitoring_sound) // replace with your icon
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .build();

        notificationManager.notify(1, notification);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isMonitoring = false;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
