package com.harshaapps.hstream.channels;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ChannelsResponse {
    @SerializedName("code")
    private int code;

    @SerializedName("message")
    private String message;

    @SerializedName("result")
    private List<Channel> result;

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Channel> getResult() {
        return result;
    }

    public void setResult(List<Channel> result) {
        this.result = result;
    }

    public boolean isSuccess() {
        return code == 200 && "Success".equalsIgnoreCase(message);
    }
}