package com.masaff.app.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

public final class MapIntentHelper {
    private MapIntentHelper() {}

    public static void openMap(Context context, double latitude, double longitude, String label) {
        Uri uri = Uri.parse("geo:" + latitude + "," + longitude + "?q="
                + latitude + "," + longitude + "(" + Uri.encode(label) + ")");
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        if (intent.resolveActivity(context.getPackageManager()) != null) {
            context.startActivity(intent);
        } else {
            Toast.makeText(context, "No maps application is installed.", Toast.LENGTH_LONG).show();
        }
    }
}
