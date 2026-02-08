package com.harshaapps.hstream;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.harshaapps.hstream.ChannelsFragment;
import com.harshaapps.hstream.R;
import com.harshaapps.hstream.MainActivity;
import com.harshaapps.hstream.auth.AuthProvider;
import com.harshaapps.hstream.auth.AuthModels;
import com.harshaapps.hstream.auth.LoginService;


public class LoginFragment extends Fragment {

    private static final String ARG_CHANNEL_ID = "channel_id";
    private static final String ARG_CHANNEL_NAME = "channel_name";

    private EditText mobileNumberEditText;
    private EditText otpEditText;
    private TextView otpSentMessage;
    private TextView channelInfoText;
    private ViewGroup otpContainer;
    private LoginService loginService;
    private AuthProvider authProvider;
    private String currentMobileNumber;
    private String channelIdToPlay;
    private String channelNameToPlay;
    private ProgressBar progressBar;
    private Button sendOtpButton;
    private Button verifyOtpButton;

    public static LoginFragment newInstance(String channelId, String channelName) {
        LoginFragment fragment = new LoginFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CHANNEL_ID, channelId);
        args.putString(ARG_CHANNEL_NAME, channelName);
        fragment.setArguments(args);
        return fragment;
    }

    // For general login without specific channel
    public static LoginFragment newInstance() {
        return new LoginFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            channelIdToPlay = getArguments().getString(ARG_CHANNEL_ID);
            channelNameToPlay = getArguments().getString(ARG_CHANNEL_NAME);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);
        initViews(view);
        initServices();
        return view;
    }

    private void initViews(View view) {
        mobileNumberEditText = view.findViewById(R.id.et_mobile_number);
        otpEditText = view.findViewById(R.id.et_otp);
        otpSentMessage = view.findViewById(R.id.tv_otp_sent);
        otpContainer = view.findViewById(R.id.otp_container);
        progressBar = view.findViewById(R.id.progress_bar);
        sendOtpButton = view.findViewById(R.id.btn_send_otp);
        verifyOtpButton = view.findViewById(R.id.btn_verify_otp);
        channelInfoText = view.findViewById(R.id.tv_channel_info); // Initialize channelInfoText

        // Set up click listeners
        sendOtpButton.setOnClickListener(v -> sendOTP());
        verifyOtpButton.setOnClickListener(v -> verifyOTP());

        // Initially hide OTP container
        otpContainer.setVisibility(View.GONE);

        // Set up back button if exists
        setupBackButton(view);

        // Update UI based on whether we have a channel to play
        updateChannelInfo();
    }

    private void setupBackButton(View view) {
        View backButton = view.findViewById(R.id.btn_back);
        if (backButton != null) {
            backButton.setOnClickListener(v -> navigateBackToChannels());
        }
    }

    private void updateChannelInfo() {
        // Update channel info text if we have a channel to play
        if (channelNameToPlay != null && channelInfoText != null) {
            channelInfoText.setText("Login to play: " + channelNameToPlay);
            channelInfoText.setVisibility(View.VISIBLE);
        } else if (channelInfoText != null) {
            // Hide the channel info if no specific channel
            channelInfoText.setVisibility(View.GONE);
        }
    }

    private void initServices() {
        loginService = new LoginService(requireContext());
        authProvider = new AuthProvider(requireContext());
    }

    private void sendOTP() {
        String mobileNumber = mobileNumberEditText.getText().toString().trim();

        if (mobileNumber.isEmpty() || mobileNumber.length() != 10) {
            showToast("Please enter a valid 10-digit mobile number");
            return;
        }

        if (!mobileNumber.matches("\\d+")) {
            showToast("Mobile number should contain only digits");
            return;
        }

        currentMobileNumber = mobileNumber;

        // Show loading state
        setLoadingState(true, true);

        loginService.sendOTP(mobileNumber, new LoginService.OTPCallback() {
            @Override
            public void onSuccess(AuthModels.OTPResponse response) {
                requireActivity().runOnUiThread(() -> {
                    setLoadingState(false, true);
                    otpSentMessage.setText("OTP sent to " + mobileNumber);
                    otpContainer.setVisibility(View.VISIBLE);
                    showToast("OTP sent successfully");

                    // Clear any previous OTP and focus on OTP field
                    otpEditText.setText("");
                    otpEditText.requestFocus();
                });
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> {
                    setLoadingState(false, true);
                    showToast("Failed to send OTP: " + error);
                });
            }
        });
    }

    private void verifyOTP() {
        String otp = otpEditText.getText().toString().trim();

        if (otp.isEmpty() || otp.length() != 6) {
            showToast("Please enter a valid 6-digit OTP");
            return;
        }

        if (!otp.matches("\\d+")) {
            showToast("OTP should contain only digits");
            return;
        }

        if (currentMobileNumber == null) {
            showToast("Please send OTP first");
            return;
        }

        // Show loading state
        setLoadingState(true, false);

        loginService.verifyOTP(currentMobileNumber, otp, new LoginService.VerifyCallback() {
            @Override
            public void onSuccess(AuthModels.VerifyResponse response) {
                requireActivity().runOnUiThread(() -> {
                    setLoadingState(false, false);
                    showToast("Login successful");
                    handleLoginSuccess();
                });
            }

            @Override
            public void onError(String error) {
                requireActivity().runOnUiThread(() -> {
                    setLoadingState(false, false);
                    showToast("Login failed: " + error);
                });
            }
        });
    }

    private void handleLoginSuccess() {
        // Store the channel ID to play after login in SharedPreferences
        if (channelIdToPlay != null) {
            authProvider.saveChannelToPlayAfterLogin(channelIdToPlay);
        }

        // Notify MainActivity about successful login
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).onLoginSuccess();
        }

        // Navigate back to ChannelsFragment
        navigateBackToChannels();
    }

    private void navigateBackToChannels() {
        if (getParentFragmentManager().getBackStackEntryCount() > 0) {
            getParentFragmentManager().popBackStack();
        } else {
            ChannelsFragment channelsFragment = new ChannelsFragment();
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_hstream, channelsFragment)
                    .commit();
        }
    }

    private void setLoadingState(boolean isLoading, boolean isSendingOtp) {
        if (getView() == null) return;

        if (isSendingOtp) {
            sendOtpButton.setEnabled(!isLoading);
            sendOtpButton.setText(isLoading ? "Sending..." : "Send OTP");
        } else {
            verifyOtpButton.setEnabled(!isLoading);
            verifyOtpButton.setText(isLoading ? "Verifying..." : "Verify OTP");
        }

        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }

        // Disable other inputs during loading
        mobileNumberEditText.setEnabled(!isLoading);
        otpEditText.setEnabled(!isLoading);
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clean up
        currentMobileNumber = null;
    }
}