package com.ovnigym.app.logic;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;

public interface WgerService {
    // Pedimos 100 resultados para asegurar que encontramos descripciones ricas
    @GET("exercise/?language=2&status=2&limit=100")
    Call<WgerResponse> getEjercicios(@Header("Authorization") String token);

    class WgerResponse {
        public List<ExerciseDetailed> results;
    }

    class ExerciseDetailed {
        public String name;
        public String description;
        public String name_original;
    }
}