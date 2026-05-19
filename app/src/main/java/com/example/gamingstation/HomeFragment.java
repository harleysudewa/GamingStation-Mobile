package com.example.gamingstation;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    private Button btnNext;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        btnNext = view.findViewById(R.id.btnNext);
        android.widget.RadioGroup rgBookingType = view.findViewById(R.id.rgBookingType);

        btnNext.setOnClickListener(v -> {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), LocationActivity.class);
                
                String bookingType = "booking";
                if (rgBookingType != null && rgBookingType.getCheckedRadioButtonId() == R.id.rbWalkIn) {
                    bookingType = "walk-in";
                }
                intent.putExtra("BOOKING_TYPE", bookingType);
                
                startActivity(intent);
            }
        });
    }
}
