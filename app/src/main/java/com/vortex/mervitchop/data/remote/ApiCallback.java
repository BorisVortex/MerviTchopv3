package com.vortex.mervitchop.data.remote;

public interface ApiCallback {
    void onSuccess(String response);

    void onError(String error);
}
