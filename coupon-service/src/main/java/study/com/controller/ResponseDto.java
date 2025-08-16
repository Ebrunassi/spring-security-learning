package study.com.controller;

public class ResponseDto<T> {
    private T response;

    public ResponseDto(T response) {
        this.response = response;
    }

    public T getResponse() {
        return response;
    }

    public void setResponse(T response) {
        this.response = response;
    }
}
