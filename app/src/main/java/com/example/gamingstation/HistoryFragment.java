package com.example.gamingstation;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.gamingstation.adapters.HistoryAdapter;
import com.example.gamingstation.network.UserService;
import com.example.gamingstation.network.models.Transaction;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private RecyclerView rvHistory;
    private ProgressBar progressBarHistory;
    private TextView tvHistoryEmpty;
    private TextView tabOngoing;
    private TextView tabFinished;
    private View indicatorOngoing;
    private View indicatorFinished;

    private HistoryAdapter adapter;

    private List<Transaction> ongoingBookings = new ArrayList<>();
    private List<Transaction> completedBookings = new ArrayList<>();

    private boolean isShowingOngoing = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvHistory = view.findViewById(R.id.rvHistory);
        progressBarHistory = view.findViewById(R.id.progressBarHistory);
        tvHistoryEmpty = view.findViewById(R.id.tvHistoryEmpty);
        tabOngoing = view.findViewById(R.id.tabOngoing);
        tabFinished = view.findViewById(R.id.tabFinished);

        indicatorOngoing = view.findViewById(R.id.indicatorOngoing);
        indicatorFinished = view.findViewById(R.id.indicatorFinished);

        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new HistoryAdapter();
        rvHistory.setAdapter(adapter);

        tabOngoing.setOnClickListener(v -> switchTab(true));
        tabFinished.setOnClickListener(v -> switchTab(false));

        fetchHistory();
    }

    private void switchTab(boolean toOngoing) {
        isShowingOngoing = toOngoing;

        if (isShowingOngoing) {
            // Active: Ongoing
            tabOngoing.setTextColor(getResources().getColor(R.color.white, null));
            tabOngoing.setTypeface(null, Typeface.BOLD);
            indicatorOngoing.setBackgroundColor(getResources().getColor(R.color.white, null));

            tabFinished.setTextColor(getResources().getColor(R.color.text_secondary, null));
            tabFinished.setTypeface(null, Typeface.NORMAL);
            indicatorFinished.setBackgroundColor(getResources().getColor(R.color.border_color, null));

            updateListUI(ongoingBookings);
        } else {
            // Active: Finished
            tabFinished.setTextColor(getResources().getColor(R.color.white, null));
            tabFinished.setTypeface(null, Typeface.BOLD);
            indicatorFinished.setBackgroundColor(getResources().getColor(R.color.white, null));

            tabOngoing.setTextColor(getResources().getColor(R.color.text_secondary, null));
            tabOngoing.setTypeface(null, Typeface.NORMAL);
            indicatorOngoing.setBackgroundColor(getResources().getColor(R.color.border_color, null));

            updateListUI(completedBookings);
        }
    }

    private void updateListUI(List<Transaction> targetList) {
        adapter.setTransactions(targetList);
        if (targetList.isEmpty()) {
            tvHistoryEmpty.setVisibility(View.VISIBLE);
            rvHistory.setVisibility(View.GONE);
        } else {
            tvHistoryEmpty.setVisibility(View.GONE);
            rvHistory.setVisibility(View.VISIBLE);
        }
    }

    private void fetchHistory() {
        if (getContext() == null) return;
        
        progressBarHistory.setVisibility(View.VISIBLE);
        rvHistory.setVisibility(View.GONE);
        tvHistoryEmpty.setVisibility(View.GONE);

        UserService.getUserBookings(getContext(), new UserService.GetBookingsCallback() {
            @Override
            public void onSuccess(List<Transaction> transactions) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    progressBarHistory.setVisibility(View.GONE);
                    ongoingBookings.clear();
                    completedBookings.clear();

                    if (transactions != null) {
                        for (Transaction tx : transactions) {
                            if (tx.orderId != null && tx.orderId.startsWith("EXT-")) {
                                continue;
                            }
                            String stat = tx.status != null ? tx.status.toLowerCase() : "";
                            if (stat.equals("completed") || stat.equals("cancelled") || stat.equals("failed")) {
                                completedBookings.add(tx);
                            } else {
                                ongoingBookings.add(tx);
                            }
                        }
                    }

                    switchTab(isShowingOngoing);
                });
            }

            @Override
            public void onError(String message) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    progressBarHistory.setVisibility(View.GONE);
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                    tvHistoryEmpty.setText(message);
                    tvHistoryEmpty.setVisibility(View.VISIBLE);
                });
            }
        });
    }
}
