package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.media.tv.TvContract;
import android.net.Uri;
import org.json.JSONObject;

final class RecommendationSources {
    private RecommendationSources() {}

    static String row(Context context, Cursor row) {
        String publisher = value(row, "package_name");
        if (!context.getPackageName().equals(publisher)) return publisher;
        String source = RecommendationRules.source(value(row, "internal_provider_id"));
        if (source != null) return source;
        try {
            Intent action = Intent.parseUri(value(row, "intent_uri"), Intent.URI_INTENT_SCHEME);
            Uri data = action.getData();
            if (action.getComponent() != null
                    && (publisher + ".PlexItemActivity").equals(action.getComponent().getClassName())
                    && data != null && "firetvui".equals(data.getScheme())
                    && "plex".equals(data.getAuthority()) && data.getQuery() == null
                    && data.getFragment() == null && PlexValues.itemPath(data.getEncodedPath()))
                return "com.plexapp.android";
        } catch (Exception unavailable) { }
        return publisher;
    }

    static String channel(Context context, String publisher, long channel) {
        if (!context.getPackageName().equals(publisher) || channel < 0) return publisher;
        try (Cursor row = context.getContentResolver().query(TvContract.buildChannelUri(channel),
                new String[] {"package_name", "internal_provider_id"}, null, null, null)) {
            if (row != null && row.moveToNext() && publisher.equals(row.getString(0))) {
                String provider = row.getString(1);
                String source = RecommendationRules.source(provider);
                if (source != null) return source;
                if (PlexFeedData.label(provider) != null) return "com.plexapp.android";
            }
        } catch (Exception unavailable) { }
        return publisher;
    }

    static boolean visible(Context context, Cursor row) {
        String source = row(context, row);
        if (source == null || source.equals(value(row, "package_name"))) return true;
        return sourceVisible(context, source);
    }

    static boolean sourceVisible(Context context, String source) {
        try {
            JSONObject app = new JSONObject(DeviceSettings.prefs(context)
                    .getString("app_visibility", "{}")).optJSONObject(source);
            return app == null || !app.optBoolean("hideWatchNext", false);
        } catch (Exception unavailable) { return true; }
    }

    private static String value(Cursor row, String column) {
        int index = row.getColumnIndex(column);
        return index < 0 || row.isNull(index) ? "" : row.getString(index);
    }
}
