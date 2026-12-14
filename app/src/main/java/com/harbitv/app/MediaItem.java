package com.harbitv.app;

public class MediaItem {
    public final String id;
    public final String title;
    public final String category;
    public final String releaseLabel;
    public final long sortTimestamp;

    public MediaItem(String id, String title, String category, String releaseLabel, long sortTimestamp) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.releaseLabel = releaseLabel;
        this.sortTimestamp = sortTimestamp;
    }
}
