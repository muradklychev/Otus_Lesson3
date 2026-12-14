package config;

public final class Config {
    public static final String DEFAULT_BASE_URL = "https://the-internet.herokuapp.com";
    public static final String BASE_URL_PROPERTY = "baseUrl";
    public static final String BASE_URL_ENV = "BASE_URL";
    private Config() {
    }

    public static String baseUrl() {
        String url = System.getProperty(BASE_URL_PROPERTY, System.getenv(BASE_URL_ENV));
        if (url == null || url.isBlank()) {
            url = DEFAULT_BASE_URL;
        }

        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static String url(String path) {
        return baseUrl() + (path.startsWith("/") ? path : "/" + path);
    }
}
