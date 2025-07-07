package vn.f19.vlo.app.common;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

@RequiredArgsConstructor
@Service
@Slf4j
@Getter
public class ConfigData {

    private Map<String, Object> configs;

    @PostConstruct
    void init() {
        // TODO Load from db
        this.configs = Map.of("version", "1.0");
    }
}
