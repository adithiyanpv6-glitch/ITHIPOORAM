package com.ithipooram.pos;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;
import fi.iki.elonen.NanoHTTPD;
import java.io.IOException;

public class PosServerService extends Service {
    private static final String CHANNEL_ID = "IthiPooramPosServerChannel";
    private LocalPosHttpServer server;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        Notification notification = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("IthiPooram POS Server Running")
                .setContentText("Waiters & TVs can connect on port 8080")
                .setSmallIcon(android.R.drawable.ic_menu_share)
                .setOngoing(true)
                .build();

        startForeground(101, notification);

        server = new LocalPosHttpServer(8080);
        try {
            server.start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (server != null) {
            server.stop();
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    CHANNEL_ID,
                    "IthiPooram POS Server",
                    NotificationManager.IMPORTANCE_LOW
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(serviceChannel);
            }
        }
    }

    private static class LocalPosHttpServer extends NanoHTTPD {
        public LocalPosHttpServer(int port) {
            super(port);
        }

        @Override
        public Response serve(IHTTPSession session) {
            String uri = session.getUri();
            if ("/api/health".equals(uri)) {
                return newFixedLengthResponse(
                        Response.Status.OK,
                        "application/json",
                        "{\"status\":\"ok\",\"service\":\"ithipooram-admin-pos\"}"
                );
            }
            return newFixedLengthResponse(
                    Response.Status.OK,
                    "application/json",
                    "{\"status\":\"running\",\"port\":8080}"
            );
        }
    }
}
