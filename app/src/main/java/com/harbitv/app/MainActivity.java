package com.harbitv.app;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private MediaAdapter moviesAdapter;
    private MediaAdapter seriesAdapter;
    private MediaAdapter animeAdapter;

    private List<MediaItem> allMoviesSortedNewestFirst = new ArrayList<>();
    private List<MediaItem> allSeriesSortedNewestFirst = new ArrayList<>();
    private List<MediaItem> allAnimeSortedNewestFirst = new ArrayList<>();

    private LinearLayout pairingPanel;
    private ImageView qrCodeImageView;
    private TextView pairingDetailsTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        moviesAdapter = new MediaAdapter();
        seriesAdapter = new MediaAdapter();
        animeAdapter = new MediaAdapter();

        setupRow(R.id.rv_latest_movies, moviesAdapter);
        setupRow(R.id.rv_latest_series, seriesAdapter);
        setupRow(R.id.rv_latest_anime, animeAdapter);

        pairingPanel = findViewById(R.id.panel_phone_pairing);
        qrCodeImageView = findViewById(R.id.iv_qr_code);
        pairingDetailsTextView = findViewById(R.id.tv_pairing_details);

        List<MediaItem> sampleData = createSampleNewestToOldestData();
        populateHomeRows(sampleData);

        Button btnAllMovies = findViewById(R.id.btn_all_movies);
        Button btnAllSeries = findViewById(R.id.btn_all_series);
        Button btnAllAnime = findViewById(R.id.btn_all_anime);
        Button btnPairPhone = findViewById(R.id.btn_pair_phone);

        btnAllMovies.setOnClickListener(v -> showAllCategory("أفلام حديثة", allMoviesSortedNewestFirst));
        btnAllSeries.setOnClickListener(v -> showAllCategory("مسلسلات حديثة", allSeriesSortedNewestFirst));
        btnAllAnime.setOnClickListener(v -> showAllCategory("الأنمي الحديث", allAnimeSortedNewestFirst));
        btnPairPhone.setOnClickListener(v -> togglePhonePairing());
    }

    private void setupRow(int recyclerViewId, MediaAdapter adapter) {
        RecyclerView rv = findViewById(recyclerViewId);
        rv.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rv.setAdapter(adapter);
    }

    private void populateHomeRows(List<MediaItem> sourceItems) {
        allMoviesSortedNewestFirst = sortNewestFirst(filterByCategory(sourceItems, "movie"));
        allSeriesSortedNewestFirst = sortNewestFirst(filterByCategory(sourceItems, "series"));
        allAnimeSortedNewestFirst = sortNewestFirst(filterByCategory(sourceItems, "anime"));

        moviesAdapter.submitList(allMoviesSortedNewestFirst);
        seriesAdapter.submitList(allSeriesSortedNewestFirst);
        animeAdapter.submitList(allAnimeSortedNewestFirst);
    }

    public static List<MediaItem> filterByCategory(List<MediaItem> source, String category) {
        List<MediaItem> filtered = new ArrayList<>();
        for (MediaItem item : source) {
            if (category.equalsIgnoreCase(item.category)) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    public static List<MediaItem> sortNewestFirst(List<MediaItem> items) {
        List<MediaItem> sorted = new ArrayList<>(items);
        Collections.sort(sorted, new Comparator<MediaItem>() {
            @Override
            public int compare(MediaItem a, MediaItem b) {
                return Long.compare(b.sortTimestamp, a.sortTimestamp);
            }
        });
        return sorted;
    }

    private void showAllCategory(String title, List<MediaItem> sortedItems) {
        StringBuilder summary = new StringBuilder(title + " (من الأحدث للأقدم): ");
        int limit = Math.min(sortedItems.size(), 5);
        for (int i = 0; i < limit; i++) {
            MediaItem m = sortedItems.get(i);
            summary.append(m.title).append(" [").append(m.releaseLabel).append("]");
            if (i < limit - 1) {
                summary.append("، ");
            }
        }
        Toast.makeText(this, summary.toString(), Toast.LENGTH_LONG).show();
    }

    private void togglePhonePairing() {
        if (pairingPanel.getVisibility() == View.VISIBLE) {
            pairingPanel.setVisibility(View.GONE);
            return;
        }
        String pairCode = "HARBI-8421";
        String payload = "HARBITV://PAIR?CODE=" + pairCode;
        Bitmap qrBitmap = QrCodeGenerator.generateMatrixQrBitmap(payload, 220);
        qrCodeImageView.setImageBitmap(qrBitmap);
        pairingDetailsTextView.setText("رمز الربط اليدوي: " + pairCode + "  |  " + payload);
        pairingPanel.setVisibility(View.VISIBLE);
    }

    private List<MediaItem> createSampleNewestToOldestData() {
        List<MediaItem> list = new ArrayList<>();
        list.add(new MediaItem("m1", "فلم مطاردة الفجر", "movie", "2026-12", 20261201L));
        list.add(new MediaItem("m2", "فلم ظل الصحراء", "movie", "2026-08", 20260815L));
        list.add(new MediaItem("m3", "فلم الشيفرة الأخيرة", "movie", "2025-11", 20251110L));
        list.add(new MediaItem("m4", "فلم مدينة الرماد", "movie", "2024-05", 20240520L));

        list.add(new MediaItem("s1", "مسلسل حافة الليل - ح12", "series", "2026-12", 20261212L));
        list.add(new MediaItem("s2", "مسلسل ملفات المجهول", "series", "2026-07", 20260705L));
        list.add(new MediaItem("s3", "مسلسل طريق العودة", "series", "2025-03", 20250318L));

        list.add(new MediaItem("a1", "أنمي نصل السماء - ح09", "anime", "2026-12", 20261214L));
        list.add(new MediaItem("a2", "أنمي حراس الشفق", "anime", "2026-09", 20260922L));
        list.add(new MediaItem("a3", "أنمي بوابة الزمن", "anime", "2025-01", 20250114L));
        return list;
    }
}