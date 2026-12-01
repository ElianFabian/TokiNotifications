package com.elianfabian.toki.benchmark.churn;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Publishes and cancels benchmark notifications from a separate app UID.
 */
public final class NotificationChurnService extends Service {
    private static final String TAG = "TokiChurn";
    private final AtomicInteger cycles = new AtomicInteger();
    private ScheduledExecutorService executor;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (executor != null || intent == null) {
            return START_NOT_STICKY;
        }
        int intervalMillis = Math.max(5, intent.getIntExtra("interval_ms", 17));
        NotificationManager manager = getSystemService(NotificationManager.class);
        Notification notification = new Notification.Builder(this)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Benchmark worker")
            .setPriority(Notification.PRIORITY_MIN)
            .build();
        executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleWithFixedDelay(() -> {
                int index = cycles.get() % 2;
                manager.notify("benchmark/worker", index + 1, notification);
                manager.cancel("benchmark/worker", 2 - index);
                cycles.incrementAndGet();
            }, 0, intervalMillis, TimeUnit.MILLISECONDS
        );
        Log.i(TAG, "Started background worker with a " + intervalMillis + " ms interval");
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (executor != null) {
            executor.shutdownNow();
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.cancel("benchmark/worker", 1);
            manager.cancel("benchmark/worker", 2);
            Log.i(TAG, "Completed " + cycles.get() + " background notification cycles");
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
