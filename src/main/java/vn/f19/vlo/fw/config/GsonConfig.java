package vn.f19.vlo.fw.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import vn.f19.vlo.fw.utils.LocalDateAdapter;

import java.time.LocalDate;

@Component
public class GsonConfig {
    @Bean
    public Gson gson() {
        return new GsonBuilder()
                .setPrettyPrinting()
                .serializeNulls()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();
    }
}
