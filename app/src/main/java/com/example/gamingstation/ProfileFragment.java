package com.example.gamingstation;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.gamingstation.network.AuthService;
import com.example.gamingstation.network.models.MeResponse;
import com.example.gamingstation.session.SessionManager;

public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getContext() == null || getActivity() == null) return;

        ProgressBar progress = view.findViewById(R.id.profileProgress);
        TextView tvError = view.findViewById(R.id.tvProfileError);
        TextView tvFullName = view.findViewById(R.id.tvProfileFullName);
        TextView tvUsername = view.findViewById(R.id.tvProfileUsername);
        TextView tvEmail = view.findViewById(R.id.tvProfileEmail);

        Button btnLogout = view.findViewById(R.id.btnLogout);

        String token = SessionManager.getSessionToken(requireContext());
        String username = SessionManager.getUsername(requireContext());
        if (token == null || token.trim().isEmpty() || username == null || username.trim().isEmpty()) {
            goToLogin();
            return;
        }

        progress.setVisibility(View.VISIBLE);
        tvError.setVisibility(View.GONE);

        AuthService.me(requireContext(), username, token, new AuthService.MeCallback() {
            @Override
            public void onSuccess(MeResponse me) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        progress.setVisibility(View.GONE);
                        tvFullName.setText(safe(me.fullName));
                        tvUsername.setText(safe(me.username));
                        tvEmail.setText(safe(me.email));

                    }
                });
            }

            @Override
            public void onError(String message, int httpCode) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        progress.setVisibility(View.GONE);
                        tvError.setText(message);
                        tvError.setVisibility(View.VISIBLE);

                        if (httpCode == 401) {
                            SessionManager.clear(requireContext());
                            goToLogin();
                        }
                    }
                });
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                progress.setVisibility(View.VISIBLE);
                tvError.setVisibility(View.GONE);
                btnLogout.setEnabled(false);

                AuthService.logout(requireContext(), username, token, new AuthService.LogoutCallback() {
                    @Override
                    public void onSuccess() {
                        if (getActivity() == null) return;
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                SessionManager.clear(requireContext());
                                btnLogout.setEnabled(true);
                                progress.setVisibility(View.GONE);
                                goToLogin();
                            }
                        });
                    }

                    @Override
                    public void onError(String message, int httpCode) {
                        if (getActivity() == null) return;
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                btnLogout.setEnabled(true);
                                progress.setVisibility(View.GONE);
                                tvError.setText(message);
                                tvError.setVisibility(View.VISIBLE);

                                if (httpCode == 401) {
                                    SessionManager.clear(requireContext());
                                    goToLogin();
                                }
                            }
                        });
                    }
                });
            }
        });
    }

    private void goToLogin() {
        if (getActivity() == null) return;
        Intent intent = new Intent(getActivity(), MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        getActivity().finish();
    }

    private String safe(String s) {
        return s == null || s.trim().isEmpty() ? "-" : s;
    }
}
