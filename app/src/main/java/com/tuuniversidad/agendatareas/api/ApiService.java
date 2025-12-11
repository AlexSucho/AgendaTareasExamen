package com.tuuniversidad.agendatareas.api;

import com.tuuniversidad.agendatareas.model.Task;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    @POST("your-unique-webhook-id")
    Call<Void> syncTask(@Body Task task);
}
