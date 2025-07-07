package vn.f19.vlo.app.common.constant;

import java.time.format.DateTimeFormatter;

public class Constant {

    public static class PAGE {
        public static final int DEFAULT_PAGE_NUMBER = 0;
        public static final int DEFAULT_SIZE = 10;
        public static final int DEFAULT_EXPORT_SIZE = 999999;
    }

    public static class ROLE {
        public static final String ADMIN = "ADMIN";
        public static final String USER = "USER";
    }

    public static class DATE_TIME {
        public static final DateTimeFormatter simpleDate = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    }

    public static class EXCEL_CONFIG {
        public static final String COMMON_DATA = "Common";
        public static final String TABLE_DATA = "Data";
    }

    public static class REDIS_CACHE {
        public static final String USER = "USER::"; //USER:+id
        public static final String TOKEN = "USER::TOKEN"; //USER:+id:TOKEN
    }

    public static class MINIO {
        public static final String AVATAR = "avatar/";
        public static final String POLICY = "policy/";
    }
}
