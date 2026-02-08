package com.harshaapps.hstream.auth;

import android.content.Context;
import android.util.Base64;
import com.google.gson.Gson;
import okhttp3.*;
import java.io.IOException;

public class LoginService {

    private static final String BASE_URL = "https://jiotvapi.media.jio.com/userservice/apis/v1/";
    private static final String DEVICE_ID = "013cd75d14515d63";
    private final Context context;
    private final OkHttpClient client;
    private final Gson gson;

    public LoginService(Context context) {
        this.context = context;
        this.client = new OkHttpClient();
        this.gson = new Gson();
    }

    public interface OTPCallback {
        void onSuccess(AuthModels.OTPResponse response);
        void onError(String error);
    }

    public interface VerifyCallback {
        void onSuccess(AuthModels.VerifyResponse response);
        void onError(String error);
    }

    public void sendOTP(String mobileNumber, OTPCallback callback) {
        new Thread(() -> {
            try {
                String encodedMobile = encodeMobileNumber(mobileNumber);

                AuthModels.OTPRequest requestBody = new AuthModels.OTPRequest(encodedMobile);
                String jsonBody = gson.toJson(requestBody);

                Request request = new Request.Builder()
                        .url(BASE_URL + "loginotp/send")
                        .post(RequestBody.create(
                                jsonBody,
                                MediaType.parse("application/json")
                        ))
                        .addHeader("appname", "RJIL_JioTV")
                        .addHeader("os", "android")
                        .addHeader("devicetype", "phone")
                        .addHeader("content-type", "application/json")
                        .addHeader("user-agent", "okhttp/4.9.3")
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    if (response.code() == 204) {
                        callback.onSuccess(new AuthModels.OTPResponse(true, "OTP sent successfully"));
                    } else {
                        callback.onError("HTTP " + response.code());
                    }
                }
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        }).start();
    }

    public void verifyOTP(String mobileNumber, String otp, VerifyCallback callback) {
        new Thread(() -> {
            try {
                String encodedMobile = encodeMobileNumber(mobileNumber);

                AuthModels.DeviceInfo deviceInfo = new AuthModels.DeviceInfo();
                deviceInfo.consumptionDeviceName = "CPH2477";
                deviceInfo.info = new AuthModels.DeviceInfo.Info();
                deviceInfo.info.type = "android";
                deviceInfo.info.platform = new AuthModels.DeviceInfo.Info.Platform();
                deviceInfo.info.platform.name = "CPH2477";
                deviceInfo.info.androidId = DEVICE_ID;

                AuthModels.VerifyRequest requestBody = new AuthModels.VerifyRequest(encodedMobile, otp, deviceInfo);
                String jsonBody = gson.toJson(requestBody);

                Request request = new Request.Builder()
                        .url(BASE_URL + "loginotp/verify")
                        .post(RequestBody.create(
                                jsonBody,
                                MediaType.parse("application/json")
                        ))
                        .addHeader("appname", "RJIL_JioTV")
                        .addHeader("os", "android")
                        .addHeader("devicetype", "phone")
                        .addHeader("content-type", "application/json")
                        .addHeader("user-agent", "okhttp/4.9.3")
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    if (response.code() == 200) {
                        String responseBody = response.body().string();
                        AuthModels.VerifyResponse verifyResponse = gson.fromJson(responseBody, AuthModels.VerifyResponse.class);

                        // Store credentials in SharedPreferences
                        AuthProvider authProvider = new AuthProvider(context);
                        authProvider.saveCredentials(responseBody);

                        callback.onSuccess(verifyResponse);
                    } else {
                        callback.onError("HTTP " + response.code());
                    }
                }
            } catch (Exception e) {
                callback.onError(e.getMessage());
            }
        }).start();
    }

    private String encodeMobileNumber(String mobileNumber) {
        String fullNumber = "+91" + mobileNumber;
        byte[] data = fullNumber.getBytes();
        return Base64.encodeToString(data, Base64.NO_WRAP);
    }
}