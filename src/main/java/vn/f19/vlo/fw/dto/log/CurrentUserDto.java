package vn.f19.vlo.fw.dto.log;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class CurrentUserDto {
    private UUID id;
    private String phoneNumber;
    private String fullName;
}
