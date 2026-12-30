package ssau.kuznetsov.webquizengine.Bdd.helpers;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;

import java.util.Base64;

public class HttpClientConfig {

    public static final String HOST = "http://localhost:";
    public static final int PORT = 8080;

    public static final String ADMIN_TRUNCATE_DATABASE = "/admin/truncate/database";
    public static final String ADMIN_CREATE_QUIZZES = "/admin/create/quizzes";
    public static final String CLIENT_API_QUIZZES = "/api/quizzes";
    public static final String CLIENT_API_QUIZ_PAGE = "/api/quizzes/page/";
    public static final String CLIENT_API_QUIZ = "/api/quiz";

    public static final HttpHeaders ADMIN_HTTP_HEADERS;
    public static final HttpEntity ADMIN_HTTP_ENTITY;

    static {
        ADMIN_HTTP_HEADERS = new HttpHeaders();
        String plainCreds = "example@example.com" + ":" + "qwerty";
        String authHeader = "Basic " + Base64.getEncoder().encodeToString(plainCreds.getBytes());
        ADMIN_HTTP_HEADERS.add("Authorization", authHeader);

        ADMIN_HTTP_ENTITY = new HttpEntity<>(null, ADMIN_HTTP_HEADERS);
    }
}
