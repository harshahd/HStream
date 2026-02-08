package com.harshaapps.hstream.auth;

import com.google.gson.annotations.SerializedName;

public class AuthModels {

    public static class OTPResponse {
        @SerializedName("success")
        public boolean success;

        @SerializedName("message")
        public String message;

        public OTPResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    public static class VerifyResponse {
        @SerializedName("sessionAttributes")
        public SessionAttributes sessionAttributes;

        @SerializedName("authToken")
        public String authToken;

        @SerializedName("refreshToken")
        public String refreshToken;

        @SerializedName("ssoToken")
        public String ssoToken;

        @SerializedName("jToken")
        public String jToken;

        @SerializedName("deviceId")
        public String deviceId;

        @SerializedName("ip")
        public String ip;

        public static class SessionAttributes {
            @SerializedName("user")
            public User user;
        }
    }

    public static class User {
        @SerializedName("commonName")
        public String commonName;

        @SerializedName("mobile")
        public String mobile;

        @SerializedName("subscriberId")
        public String subscriberId;

        @SerializedName("uid")
        public String uid;

        @SerializedName("unique")
        public String unique;
    }

    // Request models
    public static class OTPRequest {
        @SerializedName("number")
        String number;

        public OTPRequest(String number) {
            this.number = number;
        }
    }

    public static class VerifyRequest {
        @SerializedName("number")
        String number;

        @SerializedName("otp")
        String otp;

        @SerializedName("deviceInfo")
        DeviceInfo deviceInfo;

        public VerifyRequest(String number, String otp, DeviceInfo deviceInfo) {
            this.number = number;
            this.otp = otp;
            this.deviceInfo = deviceInfo;
        }
    }

    public static class DeviceInfo {
        @SerializedName("consumptionDeviceName")
        String consumptionDeviceName;

        @SerializedName("info")
        Info info;

        public static class Info {
            @SerializedName("type")
            String type;

            @SerializedName("platform")
            Platform platform;

            @SerializedName("androidId")
            String androidId;

            public static class Platform {
                @SerializedName("name")
                String name;
            }
        }
    }
}